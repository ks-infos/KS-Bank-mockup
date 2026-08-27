package com.ksbank.minibank.strict.online.notice;

import java.util.List;
import org.springframework.stereotype.Service;
import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.NOTICEDao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.CNOTICEDto;
import com.ksbank.minibank.strict.online.dto.NOTICEDto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.NumFmt;
import com.ksbank.minibank.strict.online.util.Utf2SjisException;
import com.ksbank.minibank.strict.online.util.Utf2Sjis;

@Service
public class NOTICEServiceImpl implements NOTICEService {

    private final NOTICEDao dao;

    // SQLCODE — PGM_PHASE3.java와 동일하게 클래스 자신의 필드로 둠(dto 아님)
    private int SQLCODE = 0;

    public NOTICEServiceImpl(NOTICEDao dao) {
        this.dao = dao;
    }

    public void MAIN(NOTICEDto dto) {
        CGINITService cGINITService = new CGINITService();

        PDBCONService.DB_CONNECT();             // copy 북이라면 이런식으로 할거다 라는 규칙을 미리 세워놓으면 다음번에도 copy 이 나온다면 이런형식으로 하면될것

        if ("POST".equals(WCGIDto.getCGI_METHOD())) {
            DO_CREATE(dto);                     // dto 로 받는것이라면 dto 로 받는다는걸 표시를 해두는것임
        } else {
            DO_LIST(dto);
        }

        PDBCONService.DB_DISCONNECT();           // CONNECT 도 있고 , DISCONNECT 도 있으니

        CGIRESPService cGIRESPService = new CGIRESPService();

         System.exit(0);
    }

    // DO-LIST.
    private void DO_LIST(NOTICEDto dto) {
        dto.setRESP_PTR(1);                                             // 응답 버퍼 포인터 초기화
        dto.setRESP_BUF(new StringBuilder());                                    // 응답 버퍼 비움

        dto.getRESP_BUF().append("{\"ok\":true,\"notices\":[");              // 응답 JSON 시작부("notices" 배열 여는 부분) 조립
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                        // 포인터를 현재 버퍼 길이+1로 갱신
        dto.setFIRST_ROW("Y");                                      // 첫 행 플래그 Y로 설정(EMIT-NOTICE의 콤마 구분용)
        
        // EXEC SQL OPEN C-NOTICE END-EXEC. — 툴 컨벤션: 커서는 항상 열려있는 것으로 취급하므로 코드 없음(주석만)

        List<CNOTICEDto> list = dao.select_01(dto);                             // EXEC SQL FETCH C-NOTICE INTO ... (반복 대상 전체를 한 번에 가져옴)

        for (CNOTICEDto row : list) {                                           // PERFORM UNTIL SQLCODE NOT = 0 (FETCH 반복문)
            dto.setC_DATE(row.getC_DATE());                                     // FETCH ... INTO :C-DATE
            dto.setC_TAG(row.getC_TAG());                                       // FETCH ... INTO :C-TAG
            dto.setC_TITLE(row.getC_TITLE());                                   // FETCH ... INTO :C-TITLE

            if (SQLCODE == 0) {
                EMIT_NOTICE(dto);                                               // IF SQLCODE = 0 PERFORM EMIT-NOTICE END-IF
            }
        }

        // EXEC SQL CLOSE C-NOTICE END-EXEC. — 위와 같은 이유로 코드 없음(주석만)

        dto.getRESP_BUF().append("]}");                             // 응답 JSON 마무리(배열/객체 닫기)
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                // 포인터 갱신
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                         // 최종 응답 길이 계산
    }
    // EMIT-NOTICE.
    private void EMIT_NOTICE(NOTICEDto dto) {

        if ("Y".equals(dto.getFIRST_ROW())) {
            dto.setFIRST_ROW("N");                                     // 첫 행이면 플래그만 내리고 콤마는 안 붙임
        } else {
            dto.getRESP_BUF().append(',');                                     // 두 번째 행부터는 앞에 콤마 추가
            dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                     // 포인터 갱신
        }

        dto.getRESP_BUF().append("{\"date\":\"");                            // 날짜 필드 시작
        dto.getRESP_BUF().append(dto.getC_DATE(), 0, 4);               // 날짜 앞 4자리(연도)
        dto.getRESP_BUF().append('/');
        dto.getRESP_BUF().append(dto.getC_DATE(), 4, 6);               // 날짜 중간 2자리(월)
        dto.getRESP_BUF().append('/');
        dto.getRESP_BUF().append(dto.getC_DATE(), 6, 8);               // 날짜 뒤 2자리(일)
        dto.getRESP_BUF().append("\",\"tag\":\"");
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getC_TAG()));                     // 태그(앞뒤 공백 제거)
        dto.getRESP_BUF().append("\",\"title\":\"");
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getC_TITLE()));                   // 제목(앞뒤 공백 제거)
        dto.getRESP_BUF().append("\"}");
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                          // 포인터 갱신
    }

    // DO-CREATE.
    private void DO_CREATE(NOTICEDto dto) {
        WCGIDto.setCP_NAME("title");                                       // 조회할 파라미터 이름을 title로 지정
        CGIPARMService cGIPARAMService = new CGIPARMService();                  // CGIPARM 호출
        dto.setWK_TITLE(WCGIDto.getCP_VALUE());                                 // 받아온 값을 WK-TITLE로 복사

        if (dto.getWK_TITLE().isBlank()) {
            throw CgiError.ERR_400("missing_title");                       // 제목 없으면 400 에러
        }

        dto.setHV_TITLE(dto.getWK_TITLE());                                     // DB 저장용 변수로 복사
        WCGIDto.setCP_NAME("body");                                        // 파라미터 이름을 body로 지정
        CGIPARMService cGIPARMService = new CGIPARMService();                   // CGIPARM 호출

        dto.setWK_BODY(WCGIDto.getCP_VALUE());                                   // 받아온 값을 WK-BODY로 복사
        dto.setHV_BODY(dto.getWK_BODY());                                       // DB 저장용 변수로 복사
        WCGIDto.setCP_NAME("tag");                                         // 파라미터 이름을 tag로 지정
        CGIPARMService cGIPARMService2 = new CGIPARMService();                   // CGIPARM 호출

        if ("Y".equals(WCGIDto.getCP_FOUND())) {
            dto.setWK_TAG(WCGIDto.getCP_VALUE());                                // tag가 있으면 그 값 사용
        } else {
            dto.setWK_TAG("新着");                                        // tag가 없으면 기본값 "新着"(신착)
        }
        dto.setHV_TAG(dto.getWK_TAG());                                           // DB 저장용 변수로 복사
        dto.setWK_DATE(Cobol.CURRENT_DATE());                                    // 오늘 날짜(YYYYMMDD) 취득
        dto.setHV_DATE(dto.getWK_DATE());                                       // DB 저장용 변수로 복사

        dto.setUC_OUT("");                                             // 변환 작업영역 초기화(제목, 길이 600)
        dto.setUC_INLEN(600);
        dto.setUC_OUTLEN(600);

        try {
            dto.setUC_OUT(Utf2Sjis.toDbCharset(dto.getHV_TITLE()));             // UTF-8 → Shift-JIS 인코딩 변환
        } catch (Utf2SjisException e) {
            throw CgiError.ERR_400("invalid_text_encoding");               // 변환 실패 시 400 에러
        }
        dto.setHV_TITLE(dto.getUC_OUT());                                       // 변환 결과 반영

        dto.setUC_OUT("");                                               // 변환 작업영역 초기화(본문, 길이 2000)
        dto.setUC_INLEN(2000);
        dto.setUC_OUTLEN(2000);

        try {
            dto.setUC_OUT(Utf2Sjis.toDbCharset(dto.getHV_BODY()));               // UTF-8 → Shift-JIS 인코딩 변환
        } catch (Utf2SjisException e) {
            throw CgiError.ERR_400("invalid_text_encoding");               // 변환 실패 시 400 에러
        }
        dto.setHV_BODY(dto.getUC_OUT());                                        // 변환 결과 반영

        dto.setUC_OUT("");                                              // 변환 작업영역 초기화(태그, 길이 30)
        dto.setUC_INLEN(30);
        dto.setUC_OUTLEN(30);

        try {
            dto.setUC_OUT(Utf2Sjis.toDbCharset(dto.getHV_TAG()));               // UTF-8 → Shift-JIS 인코딩 변환
        } catch (Utf2SjisException e) {
            throw CgiError.ERR_400("invalid_text_encoding");               // 변환 실패 시 400 에러
        }
        dto.setHV_TAG(dto.getUC_OUT());                                         // 변환 결과 반영

        try {
            long result = dao.select_02(dto);                                    // 공지 ID 채번(NEXTVAL)
            dto.setHV_NID(result);
        } catch (Exception e) {                                                 // 실패해도 SQLCODE 체크 안 함(COBOL 원본과 동일)
        }

        try {
            if (dto.getWK_BODY() == null || dto.getWK_BODY().isBlank()) {
                dao.insert_01(dto);                                             // 본문 없으면 NULL로 INSERT
            } else {
                dao.insert_02(dto);                                             // 본문 있으면 값 채워서 INSERT
            }
        } catch (Exception e) {                                                 // INSERT 실패 시
            // EXEC SQL ROLLBACK END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)
            PDBCONService.DB_DISCONNECT();                                      // DB 연결 해제(no-op)
            throw CgiError.ERR_500("notice_failed");                       // 500 에러
        }

        // EXEC SQL COMMIT END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)

        dto.setRESP_PTR(1);                                           // 응답 버퍼 초기화
        dto.setRESP_BUF(new StringBuilder());
        dto.getRESP_BUF().append("{\"ok\":true,\"noticeId\":");            // 응답 JSON 시작부 조립
        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_NID()));                 // 채번된 ID를 숫자 편집해서 추가
        dto.getRESP_BUF().append('}');
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                        // 포인터 갱신
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                                 // 최종 응답 길이 계산
    }
}
