package com.ksbank.minibank.strict.online.signup;

import org.springframework.stereotype.Service;
import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.SIGNUPDao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.SIGNUPDto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.Utf2SjisException;
import com.ksbank.minibank.strict.online.util.Utf2Sjis;

@Service
public class SIGNUPServiceImpl implements SIGNUPService {

    private final SIGNUPDao dao;

    public SIGNUPServiceImpl(SIGNUPDao dao) {
        this.dao = dao;
    }

    // MAIN.
    public void MAIN(SIGNUPDto dto) {
        CGINITService cGINITService = new CGINITService();                       // CALL "CGIINIT" USING CGI-ENV

        WCGIDto.setCP_NAME("kanji");                                             // MOVE "kanji" TO CP-NAME
        CGIPARMService cGIPARMService = new CGIPARMService();                    // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_KANJI(WCGIDto.getCP_VALUE());                                  // MOVE CP-VALUE TO HV-KANJI

        WCGIDto.setCP_NAME("kana");                                              // MOVE "kana" TO CP-NAME
        CGIPARMService cGIPARMService2 = new CGIPARMService();                   // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_KANA(WCGIDto.getCP_VALUE());                                   // MOVE CP-VALUE TO HV-KANA

        WCGIDto.setCP_NAME("branch");                                            // MOVE "branch" TO CP-NAME
        CGIPARMService cGIPARMService3 = new CGIPARMService();                   // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_BR(WCGIDto.getCP_VALUE().substring(0, 3));                     // MOVE CP-VALUE(1:3) TO HV-BR

        WCGIDto.setCP_NAME("type");                                              // MOVE "type" TO CP-NAME
        CGIPARMService cGIPARMService4 = new CGIPARMService();                   // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_TYPE(WCGIDto.getCP_VALUE());                                   // MOVE CP-VALUE TO HV-TYPE

        WCGIDto.setCP_NAME("pw");                                                // MOVE "pw" TO CP-NAME
        CGIPARMService cGIPARMService5 = new CGIPARMService();                   // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_PW(WCGIDto.getCP_VALUE());                                     // MOVE CP-VALUE TO HV-PW

        if (dto.getHV_KANJI() == null || dto.getHV_KANJI().isBlank()
                || dto.getHV_PW() == null || dto.getHV_PW().isBlank()) {
            throw CgiError.ERR_400("missing_required");                         // IF HV-KANJI = SPACES OR HV-PW = SPACES ... PERFORM ERR-400
        }

        dto.setUC_OUT("");                                                      // MOVE SPACES TO UC-OUT
        dto.setUC_INLEN(60);                                                    // MOVE 60 TO UC-INLEN
        dto.setUC_OUTLEN(60);                                                   // UC-OUTLEN

        try {
            dto.setUC_OUT(Utf2Sjis.toDbCharset(dto.getHV_KANJI()));             // CALL "UTF2SJIS" USING HV-KANJI UC-INLEN UC-OUT UC-OUTLEN
        } catch (Utf2SjisException e) {
            throw CgiError.ERR_400("invalid_text_encoding");                   // IF RETURN-CODE NOT = 0 ... PERFORM ERR-400
        }
        dto.setHV_KANJI(dto.getUC_OUT());                                       // MOVE UC-OUT TO HV-KANJI

        dto.setUC_OUT("");                                                      // MOVE SPACES TO UC-OUT (2번째)
        dto.setUC_INLEN(60);
        dto.setUC_OUTLEN(60);

        try {
            dto.setUC_OUT(Utf2Sjis.toDbCharset(dto.getHV_KANA()));              // CALL "UTF2SJIS" USING HV-KANA UC-INLEN UC-OUT UC-OUTLEN
        } catch (Utf2SjisException e) {
            throw CgiError.ERR_400("invalid_text_encoding");                   // IF RETURN-CODE NOT = 0 ... PERFORM ERR-400
        }
        dto.setHV_KANA(dto.getUC_OUT());                                        // MOVE UC-OUT TO HV-KANA

        if (dto.getHV_TYPE().startsWith("当座")) {
            dto.setHV_SHU("2");                                                 // MOVE '2' TO HV-SHU
        } else {
            dto.setHV_SHU("1");                                                 // MOVE '1' TO HV-SHU
        }

        dto.setHV_KAI(Cobol.CURRENT_DATE());                                    // MOVE FUNCTION CURRENT-DATE TO WK-NOW / MOVE WK-NOW(1:8) TO HV-KAI
        PDBCONService.DB_CONNECT();                                            // PERFORM DB-CONNECT

        long newno = dao.select_01(dto);                                        // EXEC SQL SELECT SEQ_KOUZA_DYN.NEXTVAL INTO :HV-NEWNO FROM DUAL
        dto.setHV_NEWNO(newno);

        try {
            dao.insert_01(dto);                                                 // EXEC SQL INSERT INTO KOUZA (...) VALUES (...)
        } catch (Exception e) {
            // EXEC SQL ROLLBACK END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_500("signup_failed");                            // MOVE "signup_failed" TO WK-ERRMSG PERFORM ERR-500
        }

        try {
            dao.insert_02(dto);                                                 // EXEC SQL INSERT INTO KOUZA_EXT (...) VALUES (...)
        } catch (Exception e) {
            // EXEC SQL ROLLBACK END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_500("signup_failed");                            // MOVE "signup_failed" TO WK-ERRMSG PERFORM ERR-500
        }

        // EXEC SQL COMMIT END-EXEC — 스프링 커넥션 풀이 대신 처리하므로 코드 없음(PGM_PHASE3.java와 동일)

        PDBCONService.DB_DISCONNECT();                                         // PERFORM DB-DISCONNECT
        BUILD_JSON(dto);                                                       // PERFORM BUILD-JSON
        CGIRESPService cGIRESPService = new CGIRESPService(dto.getRESP_BUF().toString());  // CALL "CGIRESP" USING RESP
        System.exit(0);                                                        // STOP RUN
    }

    // BUILD-JSON.
    private void BUILD_JSON(SIGNUPDto dto) {
        dto.setRESP_PTR(1);                                                    // MOVE 1 TO RESP-PTR
        dto.setRESP_BUF(new StringBuilder());                                  // MOVE SPACES TO RESP-BUF
        dto.setWK_KOUZA_Z(String.format("%07d", dto.getHV_NEWNO()));          // MOVE HV-NEWNO TO WK-KOUZA-Z

        dto.getRESP_BUF().append("{\"ok\":true,\"kouza\":\"");                // STRING '{"ok":true,"kouza":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getWK_KOUZA_Z());                         // WK-KOUZA-Z DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"branch\":\"");                        // '","branch":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_BR()));                  // FUNCTION TRIM(HV-BR) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"type\":\"");                          // '","type":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_TYPE()));                // FUNCTION TRIM(HV-TYPE) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"shubetsu\":\"");                      // '","shubetsu":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getHV_SHU());                            // HV-SHU DELIMITED SIZE
        dto.getRESP_BUF().append("\"}");                                     // '"}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                               // SUBTRACT 1 FROM RESP-PTR GIVING RESP-LEN
    }
}
