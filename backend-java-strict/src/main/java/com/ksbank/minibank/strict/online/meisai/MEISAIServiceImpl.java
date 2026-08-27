package com.ksbank.minibank.strict.online.meisai;

import org.springframework.stereotype.Service;
import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.MEISAIDao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.MEISAIDto;
import com.ksbank.minibank.strict.online.dto.MEISAIRowDto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.NumFmt;

@Service
public class MEISAIServiceImpl implements MEISAIService {

    private final MEISAIDao dao;

    // SQLCODE — PGM_PHASE3.java/NOTICE/LOAN과 동일하게 클래스 자신의 필드로 둠(dto 아님)
    private int SQLCODE = 0;

    public MEISAIServiceImpl(MEISAIDao dao) {
        this.dao = dao;
    }

    // MAIN.
    public void MAIN(MEISAIDto dto) {
        CGINITService cGINITService = new CGINITService();                       // CALL "CGIINIT" USING CGI-ENV

        WCGIDto.setCP_NAME("kouza");                                             // MOVE "kouza" TO CP-NAME
        CGIPARMService cGIPARMService = new CGIPARMService();                    // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        if (!"Y".equals(WCGIDto.getCP_FOUND())) {
            throw CgiError.ERR_400("missing_kouza");                            // IF CP-FOUND NOT = 'Y' ... PERFORM ERR-400
        }
        dto.setHV_KOUZA(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                    // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-KOUZA

        READ_FILTERS(dto);                                                      // PERFORM READ-FILTERS
        PDBCONService.DB_CONNECT();                                             // PERFORM DB-CONNECT

        // 계좌 존재 확인 + 현재 잔액
        long cnt = dao.select_01(dto);                                          // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM KOUZA WHERE KOUZA_NO=:HV-KOUZA
        dto.setHV_CNT(cnt);

        if (dto.getHV_CNT() == 0) {
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_404("kouza_not_found");                          // MOVE "kouza_not_found" TO WK-ERRMSG PERFORM ERR-404
        }

        long zan = dao.select_02(dto);                                          // EXEC SQL SELECT ZANDAKA INTO :HV-ZAN FROM KOUZA WHERE KOUZA_NO=:HV-KOUZA
        dto.setHV_ZAN(zan);

        // 전체 명세를 오름차순으로 가져와 보유하고, 부호 있는 합계를 산출
        dto.setWK_SUM(0);                                                       // MOVE 0 TO N WK-SUM

        // EXEC SQL OPEN C-MEISAI END-EXEC. — 툴 컨벤션: 커서는 항상 열려있는 것으로 취급하므로 코드 없음(주석만)

        dto.setROWS_TBL(dao.select_03(dto));                                    // EXEC SQL FETCH C-MEISAI INTO ... (LIMIT 1000으로 N>=1000 제한 반영, 전체를 한 번에 가져옴)

        for (MEISAIRowDto row : dto.getROWS_TBL()) {                            // PERFORM UNTIL SQLCODE NOT=0 OR N>=1000 (FETCH 반복문)
            if (SQLCODE == 0) {                                                 // IF SQLCODE = 0
                // ADD 1 TO N / MOVE HV-DT TO RW-DT(N) 등 — row 자체가 이미 그 결과라 별도 대입 불필요
                dto.setHV_KBN(row.getRW_KBN());                                 // CALC-DELTA가 읽을 HV-KBN(FETCH가 채운 값)
                dto.setHV_KIN(row.getRW_KIN());                                 // HV-KIN
                dto.setHV_TES(row.getRW_TES());                                 // HV-TES
                CALC_DELTA(dto);                                                // PERFORM CALC-DELTA
                dto.setWK_SUM(dto.getWK_SUM() + dto.getWK_DELTA());             // ADD WK-DELTA TO WK-SUM
            }
        }

        // EXEC SQL CLOSE C-MEISAI END-EXEC. — 위와 같은 이유로 코드 없음(주석만)

        PDBCONService.DB_DISCONNECT();                                         // PERFORM DB-DISCONNECT

        // 기수잔액 = 현재잔액 - 부호있는 합계, 이후 afterBal을 오름차순으로 확정
        dto.setWK_OPENING(dto.getHV_ZAN() - dto.getWK_SUM());                  // COMPUTE WK-OPENING = HV-ZAN - WK-SUM
        dto.setWK_RUN(dto.getWK_OPENING());                                    // MOVE WK-OPENING TO WK-RUN

        for (MEISAIRowDto row : dto.getROWS_TBL()) {                           // PERFORM VARYING I FROM 1 BY 1 UNTIL I > N
            dto.setHV_KIN(row.getRW_KIN());                                    // MOVE RW-KIN(I) TO HV-KIN
            dto.setHV_TES(row.getRW_TES());                                    // MOVE RW-TES(I) TO HV-TES
            dto.setHV_KBN(row.getRW_KBN());                                    // MOVE RW-KBN(I) TO HV-KBN
            CALC_DELTA(dto);                                                   // PERFORM CALC-DELTA
            dto.setWK_RUN(dto.getWK_RUN() + dto.getWK_DELTA());                // ADD WK-DELTA TO WK-RUN
            row.setRW_AFTER(dto.getWK_RUN());                                  // MOVE WK-RUN TO RW-AFTER(I)
        }

        BUILD_JSON(dto);                                                       // PERFORM BUILD-JSON
        CGIRESPService cGIRESPService = new CGIRESPService(dto.getRESP_BUF().toString());  // CALL "CGIRESP" USING RESP
        System.exit(0);                                                        // STOP RUN
    }

    // CALC-DELTA.
    private void CALC_DELTA(MEISAIDto dto) {
        switch (dto.getHV_KBN()) {
            case "1":
                dto.setWK_DELTA(dto.getHV_KIN());                              // WHEN '1' MOVE HV-KIN TO WK-DELTA
                break;
            case "2":
                dto.setWK_DELTA(-dto.getHV_KIN());                             // WHEN '2' COMPUTE WK-DELTA = 0 - HV-KIN
                break;
            case "3":
                dto.setWK_DELTA(-(dto.getHV_KIN() + dto.getHV_TES()));         // WHEN '3' COMPUTE WK-DELTA = 0 - (HV-KIN + HV-TES)
                break;
            default:
                dto.setWK_DELTA(0);                                            // WHEN OTHER MOVE 0 TO WK-DELTA
        }
    }

    // READ-FILTERS.
    private void READ_FILTERS(MEISAIDto dto) {
        dto.setWK_FILT_KBN("A");                                               // MOVE 'A' TO WK-FILT-KBN
        WCGIDto.setCP_NAME("kbn");                                             // MOVE "kbn" TO CP-NAME
        CGIPARMService cGIPARMServiceKbn = new CGIPARMService();               // CALL "CGIPARM" USING CGI-ENV CGI-PARAM

        if ("Y".equals(WCGIDto.getCP_FOUND())
                && !" ".equals(Cobol.picX(WCGIDto.getCP_VALUE(), 1))) {        // IF CP-FOUND='Y' AND CP-VALUE(1:1) NOT = SPACE
            if ("all".equals(Cobol.picX(WCGIDto.getCP_VALUE(), 3))) {          // IF CP-VALUE(1:3) = "all"
                dto.setWK_FILT_KBN("A");                                       // MOVE 'A' TO WK-FILT-KBN
            } else {
                dto.setWK_FILT_KBN(Cobol.picX(WCGIDto.getCP_VALUE(), 1));      // MOVE CP-VALUE(1:1) TO WK-FILT-KBN
            }
        }

        WCGIDto.setCP_NAME("from");                                            // MOVE "from" TO CP-NAME
        CGIPARMService cGIPARMServiceFrom = new CGIPARMService();              // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        if ("Y".equals(WCGIDto.getCP_FOUND())) {
            NORM_FROM(dto);                                                    // PERFORM NORM-FROM
        }

        WCGIDto.setCP_NAME("to");                                              // MOVE "to" TO CP-NAME
        CGIPARMService cGIPARMServiceTo = new CGIPARMService();                // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        if ("Y".equals(WCGIDto.getCP_FOUND())) {
            NORM_TO(dto);                                                      // PERFORM NORM-TO
        }
    }

    // NORM-FROM.
    private void NORM_FROM(MEISAIDto dto) {
        String wkTmp = WCGIDto.getCP_VALUE().replace("-", " ").replace("/", " ");  // MOVE SPACES TO WK-TMP / MOVE CP-VALUE TO WK-TMP / INSPECT WK-TMP REPLACING ALL "-"/"/" BY " "
        dto.setWK_FROM(Cobol.picX(Cobol.TRIM(wkTmp), 8));                      // MOVE FUNCTION TRIM(WK-TMP) TO WK-FROM
    }

    // NORM-TO.
    private void NORM_TO(MEISAIDto dto) {
        String wkTmp = WCGIDto.getCP_VALUE().replace("-", " ").replace("/", " ");  // MOVE SPACES TO WK-TMP / MOVE CP-VALUE TO WK-TMP / INSPECT WK-TMP REPLACING ALL "-"/"/" BY " "
        dto.setWK_TO(Cobol.picX(Cobol.TRIM(wkTmp), 8));                        // MOVE FUNCTION TRIM(WK-TMP) TO WK-TO
    }

    // BUILD-JSON.
    private void BUILD_JSON(MEISAIDto dto) {
        dto.setRESP_PTR(1);                                                    // MOVE 1 TO RESP-PTR
        dto.setRESP_BUF(new StringBuilder());                                  // MOVE SPACES TO RESP-BUF
        dto.setWK_KOUZA_Z(String.format("%07d", dto.getHV_KOUZA()));          // MOVE HV-KOUZA TO WK-KOUZA-Z

        dto.getRESP_BUF().append("{\"ok\":true,\"kouza\":\"");                // STRING '{"ok":true,"kouza":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getWK_KOUZA_Z());                         // WK-KOUZA-Z DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"rows\":[");                           // '","rows":[' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR
        dto.setFIRST_ROW("Y");                                                 // MOVE 'Y' TO FIRST-ROW

        // 최신 순(내림차순)으로 출력. 필터 적용.
        for (int i = dto.getROWS_TBL().size() - 1; i >= 0; i--) {              // PERFORM VARYING I FROM N BY -1 UNTIL I < 1
            MEISAIRowDto row = dto.getROWS_TBL().get(i);
            if ("A".equals(dto.getWK_FILT_KBN()) || dto.getWK_FILT_KBN().equals(row.getRW_KBN())) {  // IF WK-FILT-KBN='A' OR WK-FILT-KBN=RW-KBN(I)
                boolean fromOk = dto.getWK_FROM().isBlank()
                        || row.getRW_DT().substring(0, 8).compareTo(dto.getWK_FROM()) >= 0;          // WK-FROM=SPACES OR RW-DT(I)(1:8)>=WK-FROM
                boolean toOk = dto.getWK_TO().isBlank()
                        || row.getRW_DT().substring(0, 8).compareTo(dto.getWK_TO()) <= 0;            // WK-TO=SPACES OR RW-DT(I)(1:8)<=WK-TO
                if (fromOk && toOk) {
                    EMIT_ROW(dto, row);                                        // PERFORM EMIT-ROW
                }
            }
        }

        dto.getRESP_BUF().append("]}");                                       // STRING ']}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                                // SUBTRACT 1 FROM RESP-PTR GIVING RESP-LEN
    }

    // EMIT-ROW.
    private void EMIT_ROW(MEISAIDto dto, MEISAIRowDto row) {
        if ("Y".equals(dto.getFIRST_ROW())) {
            dto.setFIRST_ROW("N");                                             // IF FIRST-ROW='Y' MOVE 'N' TO FIRST-ROW
        } else {
            dto.getRESP_BUF().append(',');                                    // ELSE STRING ',' DELIMITED SIZE
            dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);
        }

        dto.getRESP_BUF().append("{\"date\":\"");                            // STRING '{"date":"' DELIMITED SIZE
        dto.getRESP_BUF().append(row.getRW_DT(), 0, 4);                       // RW-DT(I)(1:4) DELIMITED SIZE
        dto.getRESP_BUF().append('-');                                        // '-' DELIMITED SIZE
        dto.getRESP_BUF().append(row.getRW_DT(), 4, 6);                       // RW-DT(I)(5:2) DELIMITED SIZE
        dto.getRESP_BUF().append('-');                                        // '-' DELIMITED SIZE
        dto.getRESP_BUF().append(row.getRW_DT(), 6, 8);                       // RW-DT(I)(7:2) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"kbn\":\"");                           // '","kbn":"' DELIMITED SIZE
        dto.getRESP_BUF().append(row.getRW_KBN());                            // RW-KBN(I) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"kingaku\":");                         // '","kingaku":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (1번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(row.getRW_KIN()));               // MOVE RW-KIN(I) TO WK-NUM11 PERFORM FMT-NUM / TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"afterBal\":");                          // ',"afterBal":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (2번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(row.getRW_AFTER()));             // MOVE RW-AFTER(I) TO WK-NUM11 PERFORM FMT-NUM / TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"aite\":");                              // ',"aite":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (3번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(row.getRW_AITE()));              // MOVE RW-AITE(I) TO WK-NUM11 PERFORM FMT-NUM / TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"memo\":\"");                           // ',"memo":"' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (4번째 STRING)

        // 적요(VARCHAR2/Shift-JIS)를 그대로 출력. 비어있거나(SPACES) NULL(LOW-VALUES)이면 공백문자.
        if (row.getRW_TEK() != null && !row.getRW_TEK().isBlank()) {          // IF RW-TEK(I) NOT=SPACES AND RW-TEK(I) NOT=LOW-VALUES
            dto.getRESP_BUF().append(Cobol.TRIM(row.getRW_TEK()));            // STRING FUNCTION TRIM(RW-TEK(I)) DELIMITED SIZE
            dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                  // WITH POINTER RESP-PTR (5번째 STRING, 조건부)
        }

        dto.getRESP_BUF().append("\"}");                                     // STRING '"}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (마지막 STRING)
    }
}
