package com.ksbank.minibank.strict.online.loan;

import java.util.List;
import org.springframework.stereotype.Service;
import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.LOANDao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.CLOANDto;
import com.ksbank.minibank.strict.online.dto.LOANDto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.NumFmt;

@Service
public class LOANServiceImpl implements LOANService {

    private final LOANDao dao;

    // SQLCODE — PGM_PHASE3.java/NOTICE와 동일하게 클래스 자신의 필드로 둠(dto 아님)
    private int SQLCODE = 0;

    public LOANServiceImpl(LOANDao dao) {
        this.dao = dao;
    }

    // MAIN.
    public void MAIN(LOANDto dto) {
        CGINITService cGINITService = new CGINITService();                       // CALL "CGIINIT" USING CGI-ENV

        WCGIDto.setCP_NAME("kouza");                                             // MOVE "kouza" TO CP-NAME
        CGIPARMService cGIPARMService = new CGIPARMService();                    // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_KOUZA(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                    // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-KOUZA

        PDBCONService.DB_CONNECT();                                             // PERFORM DB-CONNECT

        if ("POST".equals(WCGIDto.getCGI_METHOD())) {
            DO_APPLY(dto);                                                      // IF CGI-METHOD = "POST" PERFORM DO-APPLY
        } else {
            DO_LIST(dto);                                                       // ELSE PERFORM DO-LIST
        }

        PDBCONService.DB_DISCONNECT();                                         // PERFORM DB-DISCONNECT
        CGIRESPService cGIRESPService = new CGIRESPService(dto.getRESP_BUF().toString());  // CALL "CGIRESP" USING RESP
        System.exit(0);                                                        // STOP RUN
    }

    // DO-LIST.
    private void DO_LIST(LOANDto dto) {
        dto.setRESP_PTR(1);                                                    // MOVE 1 TO RESP-PTR
        dto.setRESP_BUF(new StringBuilder());                                  // MOVE SPACES TO RESP-BUF

        dto.getRESP_BUF().append("{\"ok\":true,\"loans\":[");                 // STRING '{"ok":true,"loans":[' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR
        dto.setFIRST_ROW("Y");                                                 // MOVE 'Y' TO FIRST-ROW

        // EXEC SQL OPEN C-LOAN END-EXEC. — 툴 컨벤션: 커서는 항상 열려있는 것으로 취급하므로 코드 없음(주석만)

        List<CLOANDto> list = dao.select_01(dto);                              // EXEC SQL FETCH C-LOAN INTO ... (반복 대상 전체를 한 번에 가져옴)

        for (CLOANDto row : list) {                                            // PERFORM UNTIL SQLCODE NOT = 0 (FETCH 반복문)
            dto.setC_ID(row.getC_ID());                                        // FETCH ... INTO :C-ID
            dto.setC_PRIN(row.getC_PRIN());                                    // FETCH ... INTO :C-PRIN
            dto.setC_BAL(row.getC_BAL());                                      // FETCH ... INTO :C-BAL
            dto.setC_METHOD(row.getC_METHOD());                                // FETCH ... INTO :C-METHOD
            dto.setC_YEARS(row.getC_YEARS());                                  // FETCH ... INTO :C-YEARS

            if (SQLCODE == 0) {
                EMIT_LOAN(dto);                                                // IF SQLCODE = 0 PERFORM EMIT-LOAN END-IF
            }
        }

        // EXEC SQL CLOSE C-LOAN END-EXEC. — 위와 같은 이유로 코드 없음(주석만)

        dto.getRESP_BUF().append("]}");                                       // STRING ']}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                                // SUBTRACT 1 FROM RESP-PTR GIVING RESP-LEN
    }

    // EMIT-LOAN.
    private void EMIT_LOAN(LOANDto dto) {
        if ("Y".equals(dto.getFIRST_ROW())) {
            dto.setFIRST_ROW("N");                                             // 첫 행이면 플래그만 내리고 콤마는 안 붙임
        } else {
            dto.getRESP_BUF().append(',');                                    // 두 번째 행부터는 앞에 콤마 추가
            dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                   // 포인터 갱신
        }

        dto.getRESP_BUF().append("{\"loanId\":");                            // STRING '{"loanId":' DELIMITED SIZE
        dto.getRESP_BUF().append(NumFmt.trim(dto.getC_ID()));                 // MOVE C-ID TO WK-NUM11 / PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"principal\":");                         // ',"principal":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (1번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getC_PRIN()));               // MOVE C-PRIN TO WK-NUM11 PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"balance\":");                           // ',"balance":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (2번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getC_BAL()));                // MOVE C-BAL TO WK-NUM11 PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"method\":\"");                          // ',"method":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getC_METHOD());                          // C-METHOD DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"years\":");                           // '","years":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (3번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getC_YEARS()));              // MOVE C-YEARS TO WK-NUM11 PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append('}');                                       // '}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (4번째 STRING)
    }

    // DO-APPLY.
    private void DO_APPLY(LOANDto dto) {
        WCGIDto.setCP_NAME("amt");                                            // MOVE "amt" TO CP-NAME
        CGIPARMService cGIPARMService2 = new CGIPARMService();                 // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_AMT(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                    // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-AMT

        WCGIDto.setCP_NAME("method");                                         // MOVE "method" TO CP-NAME
        CGIPARMService cGIPARMService3 = new CGIPARMService();                 // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_METHOD(WCGIDto.getCP_VALUE().substring(0, 1));               // MOVE CP-VALUE(1:1) TO HV-METHOD

        if (!"A".equals(dto.getHV_METHOD()) && !"B".equals(dto.getHV_METHOD())
                && !"C".equals(dto.getHV_METHOD())) {
            dto.setHV_METHOD("A");                                            // IF HV-METHOD NOT='A' AND NOT='B' AND NOT='C' MOVE 'A' TO HV-METHOD END-IF
        }

        WCGIDto.setCP_NAME("years");                                          // MOVE "years" TO CP-NAME
        CGIPARMService cGIPARMService4 = new CGIPARMService();                 // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_YEARS(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                  // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-YEARS

        if (dto.getHV_AMT() <= 0) {
            throw CgiError.ERR_400("invalid_amount");                         // IF HV-AMT <= 0 ... PERFORM ERR-400
        }

        // 여신한도 체크(300만 - 현재 잔액 합계). BALANCE는 NUMBER라 SUM.
        long used = dao.select_02(dto);                                       // EXEC SQL SELECT NVL(SUM(BALANCE),0) INTO :HV-USED FROM LOAN_ASIS WHERE STATUS=RTRIM(:HV-ACT) AND KOUZA_NO=:HV-KOUZA
        dto.setHV_USED(used);

        if (dto.getHV_USED() + dto.getHV_AMT() > dto.getLOAN_AVAIL()) {
            throw CgiError.ERR_409("loan_over_limit");                        // IF (HV-USED+HV-AMT) > LOAN-AVAIL ... PERFORM ERR-409
        }

        // 계좌 존재 확인
        long cnt = dao.select_03(dto);                                        // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM KOUZA WHERE KOUZA_NO=:HV-KOUZA
        dto.setHV_CNT(cnt);

        if (dto.getHV_CNT() == 0) {
            throw CgiError.ERR_404("kouza_not_found");                        // IF HV-CNT = 0 ... PERFORM ERR-404 (COBOL 원문에 DB-DISCONNECT 없음 — 그대로 반영)
        }

        LOANDto seqRow = dao.select_04(dto);                                   // EXEC SQL SELECT SEQ_LOAN_ASIS.NEXTVAL, SEQ_TORIHIKI.NEXTVAL INTO :HV-LOANID, :HV-TID FROM DUAL
        dto.setHV_LOANID(seqRow.getHV_LOANID());
        dto.setHV_TID(seqRow.getHV_TID());

        dto.setHV_DT(Cobol.CURRENT_DATETIME14());                             // MOVE FUNCTION CURRENT-DATE TO WK-NOW / MOVE WK-NOW(1:14) TO HV-DT

        // PRINCIPAL과 BALANCE에 같은 호스트 변수를 2번 쓰면 gixpp가 같은 파라미터로
        // 접어서 INSERT가 실패하므로 별도 변수로 함(원본 COBOL 주석 그대로 보존)
        dto.setHV_BAL(dto.getHV_AMT());                                       // MOVE HV-AMT TO HV-BAL

        try {
            dao.insert_01(dto);                                               // EXEC SQL INSERT INTO LOAN_ASIS (...) VALUES (..., 2.5, RTRIM(:HV-ACT))
        } catch (Exception e) {
            LOAN_ABORT();                                                     // IF SQLCODE NOT = 0 PERFORM LOAN-ABORT END-IF
        }

        long zan = dao.select_05(dto);                                        // EXEC SQL SELECT ZANDAKA INTO :HV-ZAN FROM KOUZA WHERE KOUZA_NO=:HV-KOUZA
        dto.setHV_ZAN(zan);

        dto.setHV_ZAN(dto.getHV_ZAN() + dto.getHV_AMT());                     // ADD HV-AMT TO HV-ZAN

        try {
            dao.update_01(dto);                                               // EXEC SQL UPDATE KOUZA SET ZANDAKA=:HV-ZAN WHERE KOUZA_NO=:HV-KOUZA
        } catch (Exception e) {
            LOAN_ABORT();                                                     // IF SQLCODE NOT = 0 PERFORM LOAN-ABORT END-IF
        }

        try {
            dao.insert_02(dto);                                               // EXEC SQL INSERT INTO TORIHIKI (...) VALUES (:HV-TID,:HV-KOUZA,:HV-DT,'1',:HV-AMT,NULL,NULL,NULL)
        } catch (Exception e) {
            LOAN_ABORT();                                                     // IF SQLCODE NOT = 0 PERFORM LOAN-ABORT END-IF
        }

        // EXEC SQL COMMIT END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)

        dto.setRESP_PTR(1);                                                   // MOVE 1 TO RESP-PTR
        dto.setRESP_BUF(new StringBuilder());                                 // MOVE SPACES TO RESP-BUF

        dto.getRESP_BUF().append("{\"ok\":true,\"loanId\":");                // STRING '{"ok":true,"loanId":' DELIMITED SIZE
        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_LOANID()));            // MOVE HV-LOANID TO WK-NUM11 / PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"kouza\":\"");                          // ',"kouza":"' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (1번째 STRING)

        dto.setWK_KOUZA_Z(String.format("%07d", dto.getHV_KOUZA()));         // MOVE HV-KOUZA TO WK-KOUZA-Z
        dto.getRESP_BUF().append(dto.getWK_KOUZA_Z());                       // STRING WK-KOUZA-Z DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"amount\":");                         // '","amount":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (2번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_AMT()));               // MOVE HV-AMT TO WK-NUM11 PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append('}');                                       // '}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (3번째 STRING)
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                               // SUBTRACT 1 FROM RESP-PTR GIVING RESP-LEN
    }

    // LOAN-ABORT.
    private void LOAN_ABORT() {
        // EXEC SQL ROLLBACK END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)
        PDBCONService.DB_DISCONNECT();                                       // PERFORM DB-DISCONNECT
        throw CgiError.ERR_500("loan_failed");                               // MOVE "loan_failed" TO WK-ERRMSG PERFORM ERR-500
    }
}
