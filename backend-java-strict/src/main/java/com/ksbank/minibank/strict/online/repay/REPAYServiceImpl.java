package com.ksbank.minibank.strict.online.repay;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;
import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.REPAYDao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.REPAYDto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.NumFmt;

@Service
public class REPAYServiceImpl implements REPAYService {

    private final REPAYDao dao;

    public REPAYServiceImpl(REPAYDao dao) {
        this.dao = dao;
    }

    // MAIN.
    public void MAIN(REPAYDto dto) {
        CGINITService cGINITService = new CGINITService();                       // CALL "CGIINIT" USING CGI-ENV

        WCGIDto.setCP_NAME("loanId");                                            // MOVE "loanId" TO CP-NAME
        CGIPARMService cGIPARMService = new CGIPARMService();                    // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_LOANID(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                   // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-LOANID

        WCGIDto.setCP_NAME("principal");                                         // MOVE "principal" TO CP-NAME
        CGIPARMService cGIPARMService2 = new CGIPARMService();                   // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_PRIN(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                     // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-PRIN

        if (dto.getHV_PRIN() <= 0) {
            throw CgiError.ERR_400("invalid_amount");                           // IF HV-PRIN <= 0 ... PERFORM ERR-400
        }

        PDBCONService.DB_CONNECT();                                             // PERFORM DB-CONNECT
        dto.setHV_CNT(0);                                                       // MOVE 0 TO HV-CNT

        long cnt = dao.select_01(dto);                                          // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM LOAN_ASIS WHERE LOAN_ID=:HV-LOANID AND STATUS=RTRIM(:HV-ACT)
        dto.setHV_CNT(cnt);

        if (dto.getHV_CNT() == 0) {
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_404("loan_not_found");                           // MOVE "loan_not_found" TO WK-ERRMSG PERFORM ERR-404
        }

        REPAYDto loanRow = dao.select_02(dto);                                   // EXEC SQL SELECT BALANCE, RATE, KOUZA_NO INTO :HV-BAL, :HV-RATE, :HV-KOUZA FROM LOAN_ASIS WHERE LOAN_ID=:HV-LOANID
        dto.setHV_BAL(loanRow.getHV_BAL());                                     // INTO :HV-BAL
        dto.setHV_RATE(loanRow.getHV_RATE());                                   // INTO :HV-RATE
        dto.setHV_KOUZA(loanRow.getHV_KOUZA());                                 // INTO :HV-KOUZA

        if (dto.getHV_PRIN() > dto.getHV_BAL()) {
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_409("over_balance");                             // MOVE "over_balance" TO WK-ERRMSG PERFORM ERR-409
        }

        // 경과이자 = round(잔액 * 연이율% / 100 / 12)
        BigDecimal wkCalc = BigDecimal.valueOf(dto.getHV_BAL())
                .multiply(dto.getHV_RATE())
                .divide(BigDecimal.valueOf(1200), 3, RoundingMode.DOWN);        // COMPUTE WK-CALC = HV-BAL * HV-RATE / 100 / 12
        dto.setHV_INT(wkCalc.add(new BigDecimal("0.5")).setScale(0, RoundingMode.FLOOR).longValueExact());  // COMPUTE HV-INT = FUNCTION INTEGER(WK-CALC + 0.5)

        dto.setHV_FEE(550);                                                     // MOVE 550 TO HV-FEE
        dto.setHV_TOTAL(dto.getHV_PRIN() + dto.getHV_INT() + dto.getHV_FEE());  // COMPUTE HV-TOTAL = HV-PRIN + HV-INT + HV-FEE

        long zan = dao.select_03(dto);                                          // EXEC SQL SELECT ZANDAKA INTO :HV-ZAN FROM KOUZA WHERE KOUZA_NO=:HV-KOUZA
        dto.setHV_ZAN(zan);

        if (dto.getHV_ZAN() < dto.getHV_TOTAL()) {
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_409("insufficient_funds");                       // MOVE "insufficient_funds" TO WK-ERRMSG PERFORM ERR-409
        }

        dto.setHV_NEWBAL(dto.getHV_BAL() - dto.getHV_PRIN());                   // COMPUTE HV-NEWBAL = HV-BAL - HV-PRIN
        dto.setWK_CLOSED("N");                                                  // MOVE 'N' TO WK-CLOSED
        if (dto.getHV_NEWBAL() <= 0) {
            dto.setWK_CLOSED("Y");                                              // IF HV-NEWBAL <= 0 MOVE 'Y' TO WK-CLOSED END-IF
        }

        // ===== 트랜잭션 =====
        dto.setHV_ZAN(dto.getHV_ZAN() - dto.getHV_TOTAL());                     // SUBTRACT HV-TOTAL FROM HV-ZAN

        try {
            dao.update_01(dto);                                                 // EXEC SQL UPDATE KOUZA SET ZANDAKA=:HV-ZAN WHERE KOUZA_NO=:HV-KOUZA
        } catch (Exception e) {
            RP_ABORT();                                                         // IF SQLCODE NOT = 0 PERFORM RP-ABORT END-IF
        }

        if ("Y".equals(dto.getWK_CLOSED())) {
            try {
                dao.update_02(dto);                                             // EXEC SQL UPDATE LOAN_ASIS SET BALANCE=0, STATUS=RTRIM(:HV-CLST), CLOSED_DATE=TRUNC(SYSDATE) WHERE LOAN_ID=:HV-LOANID
            } catch (Exception e) {
                RP_ABORT();
            }
        } else {
            try {
                dao.update_03(dto);                                             // EXEC SQL UPDATE LOAN_ASIS SET BALANCE=:HV-NEWBAL WHERE LOAN_ID=:HV-LOANID
            } catch (Exception e) {
                RP_ABORT();
            }
        }
        // IF SQLCODE NOT = 0 PERFORM RP-ABORT END-IF (위 두 UPDATE 각각의 catch에서 처리)

        long repid = dao.select_04(dto);                                        // EXEC SQL SELECT SEQ_REPAY_ASIS.NEXTVAL INTO :HV-REPID FROM DUAL
        dto.setHV_REPID(repid);

        try {
            dao.insert_01(dto);                                                 // EXEC SQL INSERT INTO LOAN_REPAY_ASIS (...) VALUES (...)
        } catch (Exception e) {
            RP_ABORT();                                                         // IF SQLCODE NOT = 0 PERFORM RP-ABORT END-IF
        }

        // EXEC SQL COMMIT END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)

        PDBCONService.DB_DISCONNECT();                                         // PERFORM DB-DISCONNECT
        BUILD_JSON(dto);                                                       // PERFORM BUILD-JSON
        CGIRESPService cGIRESPService = new CGIRESPService(dto.getRESP_BUF().toString());  // CALL "CGIRESP" USING RESP
        System.exit(0);                                                        // STOP RUN
    }

    // RP-ABORT.
    private void RP_ABORT() {
        // EXEC SQL ROLLBACK END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)
        PDBCONService.DB_DISCONNECT();                                         // PERFORM DB-DISCONNECT
        throw CgiError.ERR_500("repay_failed");                                // MOVE "repay_failed" TO WK-ERRMSG PERFORM ERR-500
    }

    // BUILD-JSON.
    private void BUILD_JSON(REPAYDto dto) {
        dto.setRESP_PTR(1);                                                    // MOVE 1 TO RESP-PTR
        dto.setRESP_BUF(new StringBuilder());                                  // MOVE SPACES TO RESP-BUF

        dto.getRESP_BUF().append("{\"ok\":true,\"loanId\":");                 // STRING '{"ok":true,"loanId":' DELIMITED SIZE
        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_LOANID()));             // MOVE HV-LOANID TO WK-NUM11 / PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"principal\":");                          // ',"principal":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (1번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_PRIN()));               // MOVE HV-PRIN TO WK-NUM11 PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"interest\":");                           // ',"interest":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (2번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_INT()));                // MOVE HV-INT TO WK-NUM11 PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"fee\":550,\"total\":");                  // ',"fee":550,"total":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (3번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_TOTAL()));              // MOVE HV-TOTAL TO WK-NUM11 PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"loanBalance\":");                        // ',"loanBalance":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (4번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_NEWBAL()));             // MOVE HV-NEWBAL TO WK-NUM11 PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"closed\":");                             // ',"closed":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (5번째 STRING)

        if ("Y".equals(dto.getWK_CLOSED())) {
            dto.getRESP_BUF().append("true}");                                 // STRING 'true}' DELIMITED SIZE INTO RESP-BUF WITH POINTER RESP-PTR
        } else {
            dto.getRESP_BUF().append("false}");                                // STRING 'false}' DELIMITED SIZE INTO RESP-BUF WITH POINTER RESP-PTR
        }
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (6번째 STRING)

        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                                // SUBTRACT 1 FROM RESP-PTR GIVING RESP-LEN
    }
}
