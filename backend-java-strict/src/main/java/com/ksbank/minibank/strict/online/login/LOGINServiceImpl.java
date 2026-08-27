package com.ksbank.minibank.strict.online.login;

import org.springframework.stereotype.Service;

import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.LOGINDao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.LOGINDto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.NumFmt;

@Service
public class LOGINServiceImpl implements LOGINService {

    private final LOGINDao dao;

    public LOGINServiceImpl(LOGINDao dao) {
        this.dao = dao;
    }

    // MAIN.
    public void MAIN(LOGINDto dto) {
        CGINITService CGINITService = new CGINITService();                       // CGIINIT 호출
        WCGIDto.setCP_NAME("branch");                                            // 파라미터 이름을 branch로 지정

        CGIPARMService cGIPARAMService = new CGIPARMService();                  // CGIPARM 호출
        dto.setHV_BR(WCGIDto.getCP_VALUE().substring(0, 3));                     // 받은 값 앞 3자리를 HV-BR로
        WCGIDto.setCP_NAME("acct");                                              // 파라미터 이름을 acct로 지정

        CGIPARMService cGIPARMService2 = new CGIPARMService();                  // CGIPARM 호출
        dto.setHV_KOUZA(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                    // 숫자로 변환해서 HV-KOUZA로
        WCGIDto.setCP_NAME("pw");                                                // 파라미터 이름을 pw로 지정

        CGIPARMService cGIPARMService3 = new CGIPARMService();                  // CGIPARM 호출
        dto.setHV_PW(WCGIDto.getCP_VALUE());                                     // 받은 값을 HV-PW로

        if (dto.getHV_PW() == null || dto.getHV_PW().isBlank()) {
            throw CgiError.ERR_409("invalid_login");                             // 비밀번호 없으면 409 에러
        }
        PDBCONService.DB_CONNECT();                                             // DB 연결

        long cnt = dao.select_01(dto);                                          // 계정/비밀번호 일치 건수 조회
        dto.setHV_CNT(cnt);

        if (dto.getHV_CNT() == 0) {
            PDBCONService.DB_DISCONNECT();                                      // 일치하는 계정 없으면 DB 연결 해제
            throw CgiError.ERR_409("invalid_login");                             // 후 409 에러
        }

        LOGINDto row = dao.select_02(dto);                                      // 계좌 상세 정보 조회
        dto.setHV_KANJI(row.getHV_KANJI());                                     // 명의(한자)
        dto.setHV_SHU(row.getHV_SHU());                                         // 종별
        dto.setHV_ZAN(row.getHV_ZAN());                                         // 잔액
        dto.setHV_JOU(row.getHV_JOU());                                         // 상태
        dto.setHV_TYPE(row.getHV_TYPE());                                       // 계좌 유형

        PDBCONService.DB_DISCONNECT();                                          // DB 연결 해제
        BUILD_JSON(dto);                                                        // 응답 JSON 조립
        CGIRESPService cGIRESPService = new CGIRESPService(dto.getRESP_BUF().toString());  // 응답 전송
        System.exit(0);                                                        // STOP RUN
    }

    // BUILD-JSON.
    private void BUILD_JSON(LOGINDto dto) {
        dto.setRESP_PTR(1);                                                     // 응답 버퍼 포인터 초기화
        dto.setRESP_BUF(new StringBuilder());                                   // 응답 버퍼 비움
        dto.setWK_KOUZA_Z(String.format("%07d", dto.getHV_KOUZA()));           // 계좌번호를 7자리로 편집

        dto.getRESP_BUF().append("{\"ok\":true,\"kouza\":\"");                 // 응답 JSON 시작부 조립
        dto.getRESP_BUF().append(dto.getWK_KOUZA_Z());                          // 계좌번호(7자리)
        dto.getRESP_BUF().append("\",\"branch\":\"");
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_BR()));                    // 지점 코드(공백 제거)
        dto.getRESP_BUF().append("\",\"meigiKanji\":\"");
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_KANJI()));                 // 명의(공백 제거)
        dto.getRESP_BUF().append("\",\"shubetsu\":\"");
        dto.getRESP_BUF().append(dto.getHV_SHU());                              // 종별
        dto.getRESP_BUF().append("\",\"type\":\"");
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_TYPE()));                  // 계좌 유형(공백 제거)
        dto.getRESP_BUF().append("\",\"joutai\":\"");
        dto.getRESP_BUF().append(dto.getHV_JOU());                              // 상태
        dto.getRESP_BUF().append("\",\"zandaka\":");                            // 잔액 필드(숫자라 따옴표 없음)
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                        // 포인터 갱신

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_ZAN()));                 // 잔액 숫자 편집(FMT-NUM+TRIM)
        dto.getRESP_BUF().append('}');
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                        // 포인터 갱신
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                                  // 최종 응답 길이 계산
    }
}
