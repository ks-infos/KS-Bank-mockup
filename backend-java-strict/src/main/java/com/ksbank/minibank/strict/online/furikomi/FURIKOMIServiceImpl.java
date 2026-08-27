package com.ksbank.minibank.strict.online.furikomi;

import org.springframework.stereotype.Service;
import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.FURIKOMIDao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.FURIKOMIDto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.NumFmt;

@Service
public class FURIKOMIServiceImpl implements FURIKOMIService {

    private final FURIKOMIDao dao;

    public FURIKOMIServiceImpl(FURIKOMIDao dao) {
        this.dao = dao;
    }

    // MAIN.
    public void MAIN(FURIKOMIDto dto) {
        CGINITService cGINITService = new CGINITService();                       // CALL "CGIINIT" USING CGI-ENV

        WCGIDto.setCP_NAME("kouza");                                             // MOVE "kouza" TO CP-NAME
        CGIPARMService cGIPARMService = new CGIPARMService();                    // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        if (!"Y".equals(WCGIDto.getCP_FOUND())) {
            throw CgiError.ERR_400("missing_kouza");                            // IF CP-FOUND NOT = 'Y' ... PERFORM ERR-400
        }
        dto.setHV_KOUZA(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                    // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-KOUZA

        WCGIDto.setCP_NAME("aite");                                              // MOVE "aite" TO CP-NAME
        CGIPARMService cGIPARMService2 = new CGIPARMService();                   // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        if (!"Y".equals(WCGIDto.getCP_FOUND())) {
            throw CgiError.ERR_400("missing_aite");                             // IF CP-FOUND NOT = 'Y' ... PERFORM ERR-400
        }
        dto.setHV_AITE(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                     // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-AITE

        WCGIDto.setCP_NAME("kingaku");                                           // MOVE "kingaku" TO CP-NAME
        CGIPARMService cGIPARMService3 = new CGIPARMService();                   // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_AMT(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                      // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-AMT

        if (dto.getHV_AMT() <= 0) {
            throw CgiError.ERR_400("invalid_amount");                           // IF HV-AMT <= 0 ... PERFORM ERR-400
        }

        dto.setHV_FEE(110);                                                     // MOVE 110 TO HV-FEE
        dto.setHV_TOTAL(dto.getHV_AMT() + dto.getHV_FEE());                     // ADD HV-AMT HV-FEE GIVING HV-TOTAL

        PDBCONService.DB_CONNECT();                                             // PERFORM DB-CONNECT
        dto.setWK_FOUND("N");                                                   // MOVE 'N' TO WK-FOUND

        FURIKOMIDto row = dao.select_01(dto);                                    // EXEC SQL SELECT ZANDAKA, JOUTAI INTO :HV-ZAN, :HV-JOU FROM KOUZA WHERE KOUZA_NO=:HV-KOUZA
        if (row != null) {
            dto.setHV_ZAN(row.getHV_ZAN());                                     // INTO :HV-ZAN
            dto.setHV_JOU(row.getHV_JOU());                                     // INTO :HV-JOU
            dto.setWK_FOUND("Y");                                               // IF SQLCODE = 0 MOVE 'Y' TO WK-FOUND END-IF
        }

        if (!"Y".equals(dto.getWK_FOUND())) {
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_404("kouza_not_found");                          // MOVE "kouza_not_found" TO WK-ERRMSG PERFORM ERR-404
        }

        if ("9".equals(dto.getHV_JOU())) {
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_409("account_frozen");                           // MOVE "account_frozen" TO WK-ERRMSG PERFORM ERR-409
        }

        if (dto.getHV_ZAN() < dto.getHV_TOTAL()) {
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_409("insufficient_funds");                       // MOVE "insufficient_funds" TO WK-ERRMSG PERFORM ERR-409
        }

        // 振込先が自行に存在するか
        long cnt = dao.select_02(dto);                                          // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM KOUZA WHERE KOUZA_NO=:HV-AITE
        dto.setHV_CNT(cnt);
        dto.setWK_AITE_CNT(dto.getHV_CNT());                                    // MOVE HV-CNT TO WK-AITE-CNT

        FURIKOMIDto seqRow = dao.select_03(dto);                                 // EXEC SQL SELECT SEQ_TORIHIKI.NEXTVAL, SEQ_RECEIPT_ASIS.NEXTVAL INTO :HV-TID, :HV-RSEQ FROM DUAL
        dto.setHV_TID(seqRow.getHV_TID());
        dto.setHV_RSEQ(seqRow.getHV_RSEQ());

        dto.setHV_DT(Cobol.CURRENT_DATETIME14());                               // MOVE FUNCTION CURRENT-DATE TO WK-NOW / MOVE WK-NOW(1:14) TO HV-DT

        // ===== 원자적 트랜잭션 시작 =====
        dto.setHV_ZAN(dto.getHV_ZAN() - dto.getHV_TOTAL());                     // SUBTRACT HV-TOTAL FROM HV-ZAN

        try {
            dao.update_01(dto);                                                 // EXEC SQL UPDATE KOUZA SET ZANDAKA=:HV-ZAN WHERE KOUZA_NO=:HV-KOUZA
        } catch (Exception e) {
            TXN_ABORT();                                                        // IF SQLCODE NOT = 0 PERFORM TXN-ABORT END-IF
        }

        try {
            dao.insert_01(dto);                                                 // EXEC SQL INSERT INTO TORIHIKI (...) VALUES (:HV-TID,...) (출금측)
        } catch (Exception e) {
            TXN_ABORT();                                                        // IF SQLCODE NOT = 0 PERFORM TXN-ABORT END-IF
        }

        if (dto.getWK_AITE_CNT() > 0) {
            long azan = dao.select_04(dto);                                     // EXEC SQL SELECT ZANDAKA INTO :HV-AZAN FROM KOUZA WHERE KOUZA_NO=:HV-AITE
            dto.setHV_AZAN(azan);

            dto.setHV_AZAN(dto.getHV_AZAN() + dto.getHV_AMT());                 // ADD HV-AMT TO HV-AZAN

            try {
                dao.update_02(dto);                                             // EXEC SQL UPDATE KOUZA SET ZANDAKA=:HV-AZAN WHERE KOUZA_NO=:HV-AITE
            } catch (Exception e) {
                TXN_ABORT();                                                    // IF SQLCODE NOT = 0 PERFORM TXN-ABORT END-IF
            }

            long tid2 = dao.select_05(dto);                                     // EXEC SQL SELECT SEQ_TORIHIKI.NEXTVAL INTO :HV-TID2 FROM DUAL
            dto.setHV_TID2(tid2);

            try {
                dao.insert_02(dto);                                             // EXEC SQL INSERT INTO TORIHIKI (...) VALUES (:HV-TID2,...) (입금측)
            } catch (Exception e) {
                TXN_ABORT();                                                    // IF SQLCODE NOT = 0 PERFORM TXN-ABORT END-IF
            }
        }

        // EXEC SQL COMMIT END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)
        // ===== 원자적 트랜잭션 종료 =====
        // HV-ZAN은 이미 이체 후 잔액(위에서 차감 완료)

        PDBCONService.DB_DISCONNECT();                                         // PERFORM DB-DISCONNECT
        MAKE_RCPT(dto);                                                        // PERFORM MAKE-RCPT
        BUILD_JSON(dto);                                                       // PERFORM BUILD-JSON
        CGIRESPService cGIRESPService = new CGIRESPService(dto.getRESP_BUF().toString());  // CALL "CGIRESP" USING RESP
        System.exit(0);                                                        // STOP RUN
    }

    // TXN-ABORT.
    private void TXN_ABORT() {
        // EXEC SQL ROLLBACK END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)
        PDBCONService.DB_DISCONNECT();                                         // PERFORM DB-DISCONNECT
        throw CgiError.ERR_500("transfer_failed");                             // MOVE "transfer_failed" TO WK-ERRMSG PERFORM ERR-500
    }

    // MAKE-RCPT.
    private void MAKE_RCPT(FURIKOMIDto dto) {
        dto.setRCPT("");                                                       // MOVE SPACES TO RCPT
        String wkNum11U = String.format("%04d", dto.getHV_RSEQ() % 10000);     // MOVE FUNCTION MOD(HV-RSEQ, 10000) TO WK-NUM11-U / WK-NUM11-U(8:4)
        dto.setRCPT("WEB" + dto.getHV_DT().substring(0, 8) + "-" + wkNum11U);  // STRING "WEB" DELIMITED SIZE HV-DT(1:8) DELIMITED SIZE "-" DELIMITED SIZE WK-NUM11-U(8:4) DELIMITED SIZE INTO RCPT (WITH POINTER 없음 — 처음부터 새로 씀)
    }

    // BUILD-JSON.
    private void BUILD_JSON(FURIKOMIDto dto) {
        dto.setRESP_PTR(1);                                                    // MOVE 1 TO RESP-PTR
        dto.setRESP_BUF(new StringBuilder());                                  // MOVE SPACES TO RESP-BUF
        dto.setWK_KOUZA_Z(String.format("%07d", dto.getHV_KOUZA()));          // MOVE HV-KOUZA TO WK-KOUZA-Z

        dto.getRESP_BUF().append("{\"ok\":true,\"kouza\":\"");                // STRING '{"ok":true,"kouza":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getWK_KOUZA_Z());                         // WK-KOUZA-Z DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (1번째 STRING)

        dto.setWK_KOUZA_Z(String.format("%07d", dto.getHV_AITE()));           // MOVE HV-AITE TO WK-KOUZA-Z
        dto.getRESP_BUF().append("\",\"aite\":\"");                          // STRING '","aite":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getWK_KOUZA_Z());                         // WK-KOUZA-Z DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"receipt\":\"");                       // '","receipt":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getRCPT()));                   // FUNCTION TRIM(RCPT) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"dt\":\"");                            // '","dt":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getHV_DT());                             // HV-DT DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"fee\":110,\"afterBal\":");            // '","fee":110,"afterBal":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (2번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_ZAN()));                // MOVE HV-ZAN TO WK-NUM11 / PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append('}');                                        // '}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (3번째 STRING)
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                                // SUBTRACT 1 FROM RESP-PTR GIVING RESP-LEN
    }
}
