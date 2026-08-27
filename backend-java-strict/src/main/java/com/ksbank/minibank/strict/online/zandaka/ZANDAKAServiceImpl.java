package com.ksbank.minibank.strict.online.zandaka;

import org.springframework.stereotype.Service;
import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.ZANDAKADao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.ZANDAKADto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.NumFmt;

@Service
public class ZANDAKAServiceImpl implements ZANDAKAService {

    private final ZANDAKADao dao;

    public ZANDAKAServiceImpl(ZANDAKADao dao) {
        this.dao = dao;
    }

    // MAIN.
    public void MAIN(ZANDAKADto dto) {
        CGINITService cGINITService = new CGINITService();                       // CALL "CGIINIT" USING CGI-ENV
        WCGIDto.setCP_NAME("kouza");                                             // MOVE "kouza" TO CP-NAME

        CGIPARMService cGIPARMService = new CGIPARMService();                    // CALL "CGIPARM" USING CGI-ENV CGI-PARAM

        if (!"Y".equals(WCGIDto.getCP_FOUND())) {
            throw CgiError.ERR_400("missing_kouza");                             // IF CP-FOUND NOT = 'Y' ... PERFORM ERR-400
        }

        dto.setHV_KOUZA(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                    // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-KOUZA
        PDBCONService.DB_CONNECT();                                             // PERFORM DB-CONNECT

        ZANDAKADto row = dao.select_01(dto);                                     // EXEC SQL SELECT ... INTO ... FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA
        if (row != null) {
            dto.setHV_KANJI(row.getHV_KANJI());                                  // INTO :HV-KANJI
            dto.setHV_KANA(row.getHV_KANA());                                    // INTO :HV-KANA
            dto.setHV_SHU(row.getHV_SHU());                                      // INTO :HV-SHU
            dto.setHV_ZAN(row.getHV_ZAN());                                      // INTO :HV-ZAN
            dto.setHV_JOU(row.getHV_JOU());                                      // INTO :HV-JOU
            dto.setWK_FOUND("Y");                                                // IF SQLCODE = 0 MOVE 'Y' TO WK-FOUND END-IF
        }

        PDBCONService.DB_DISCONNECT();                                          // PERFORM DB-DISCONNECT

        if (!"Y".equals(dto.getWK_FOUND())) {
            throw CgiError.ERR_404("kouza_not_found");                          // IF WK-FOUND NOT = 'Y' ... PERFORM ERR-404
        }

        BUILD_JSON(dto);                                                        // PERFORM BUILD-JSON
        CGIRESPService cGIRESPService = new CGIRESPService(dto.getRESP_BUF().toString());  // CALL "CGIRESP" USING RESP
        System.exit(0);                                                         // STOP RUN
    }

    // BUILD-JSON.
    private void BUILD_JSON(ZANDAKADto dto) {
        dto.setRESP_PTR(1);                                                     // MOVE 1 TO RESP-PTR
        dto.setRESP_BUF(new StringBuilder());                                   // MOVE SPACES TO RESP-BUF
        dto.setWK_KOUZA_Z(String.format("%07d", dto.getHV_KOUZA()));           // MOVE HV-KOUZA TO WK-KOUZA-Z

        dto.getRESP_BUF().append("{\"ok\":true,\"kouza\":\"");                 // STRING '{"ok":true,"kouza":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getWK_KOUZA_Z());                          // WK-KOUZA-Z DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"meigiKanji\":\"");                      // '","meigiKanji":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_KANJI()));                // FUNCTION TRIM(HV-KANJI) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"meigiKana\":\"");                       // '","meigiKana":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_KANA()));                 // FUNCTION TRIM(HV-KANA) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"shubetsu\":\"");                        // '","shubetsu":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getHV_SHU());                             // HV-SHU DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"zandaka\":");                          // '","zandaka":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (첫 번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_ZAN()));                // MOVE HV-ZAN TO WK-NUM11 / PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"joutai\":\"");                           // ',"joutai":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getHV_JOU());                            // HV-JOU DELIMITED SIZE
        dto.getRESP_BUF().append("\"}");                                      // '"}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                      // WITH POINTER RESP-PTR (두 번째 STRING)
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                               // SUBTRACT 1 FROM RESP-PTR GIVING RESP-LEN
    }
}
