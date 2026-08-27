package com.ksbank.minibank.strict.online.holdings;

import org.springframework.stereotype.Service;
import com.ksbank.minibank.strict.online.cgi.CGINITService;
import com.ksbank.minibank.strict.online.cgi.CGIPARMService;
import com.ksbank.minibank.strict.online.cgi.CGIRESPService;
import com.ksbank.minibank.strict.online.cgi.WCGIDto;
import com.ksbank.minibank.strict.online.dao.HOLDINGSDao;
import com.ksbank.minibank.strict.online.db.PDBCONService;
import com.ksbank.minibank.strict.online.dto.HOLDINGSDto;
import com.ksbank.minibank.strict.online.err.CgiError;
import com.ksbank.minibank.strict.online.util.Cobol;
import com.ksbank.minibank.strict.online.util.NumFmt;

@Service
public class HOLDINGSServiceImpl implements HOLDINGSService {

    private final HOLDINGSDao dao;

    public HOLDINGSServiceImpl(HOLDINGSDao dao) {
        this.dao = dao;
    }

    // MAIN.
    public void MAIN(HOLDINGSDto dto) {
        CGINITService cGINITService = new CGINITService();                       // CALL "CGIINIT" USING CGI-ENV
        WCGIDto.setCP_NAME("kouza");                                             // MOVE "kouza" TO CP-NAME

        CGIPARMService cGIPARMService = new CGIPARMService();                    // CALL "CGIPARM" USING CGI-ENV CGI-PARAM
        dto.setHV_KOUZA(Cobol.NUMVAL(WCGIDto.getCP_VALUE()));                    // MOVE FUNCTION NUMVAL(CP-VALUE) TO HV-KOUZA
        PDBCONService.DB_CONNECT();                                             // PERFORM DB-CONNECT
        dto.setHV_CNT(0);                                                       // MOVE 0 TO HV-CNT

        long cnt = dao.select_01(dto);                                          // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA
        dto.setHV_CNT(cnt);

        if (dto.getHV_CNT() == 0) {
            PDBCONService.DB_DISCONNECT();                                      // PERFORM DB-DISCONNECT
            throw CgiError.ERR_404("kouza_not_found");                          // MOVE "kouza_not_found" TO WK-ERRMSG PERFORM ERR-404
        }

        HOLDINGSDto row = dao.select_02(dto);                                    // EXEC SQL SELECT K.MEIGI_KANJI,... FROM KOUZA K, KOUZA_EXT X WHERE ...
        dto.setHV_KANJI(row.getHV_KANJI());                                     // INTO :HV-KANJI
        dto.setHV_SHU(row.getHV_SHU());                                         // INTO :HV-SHU
        dto.setHV_ZAN(row.getHV_ZAN());                                         // INTO :HV-ZAN
        dto.setHV_JOU(row.getHV_JOU());                                         // INTO :HV-JOU
        dto.setHV_TYPE(row.getHV_TYPE());                                       // INTO :HV-TYPE
        dto.setHV_BR(row.getHV_BR());                                           // INTO :HV-BR
        dto.setHV_PRIM(row.getHV_PRIM());                                       // INTO :HV-PRIM
        dto.setHV_BIRTH(row.getHV_BIRTH());                                     // INTO :HV-BIRTH:IND-BIRTH
        dto.setHV_SEX(row.getHV_SEX());                                         // INTO :HV-SEX:IND-SEX
        dto.setHV_ZIP(row.getHV_ZIP());                                         // INTO :HV-ZIP:IND-ZIP
        dto.setHV_ADDR(row.getHV_ADDR());                                       // INTO :HV-ADDR:IND-ADDR
        dto.setHV_PHONE(row.getHV_PHONE());                                     // INTO :HV-PHONE:IND-PHONE
        dto.setHV_EMAIL(row.getHV_EMAIL());                                     // INTO :HV-EMAIL:IND-EMAIL
        dto.setHV_JOB(row.getHV_JOB());                                         // INTO :HV-JOB:IND-JOB

        // 신규 계좌는 KOUZA_EXT 프로필 열이 NULL — 인디케이터(IND-x < 0) 대신 필드가 null인지로 판정
        if (dto.getHV_BIRTH() == null) {
            dto.setHV_BIRTH("");                                                // IF IND-BIRTH < 0 MOVE SPACES TO HV-BIRTH END-IF
        }
        if (dto.getHV_SEX() == null) {
            dto.setHV_SEX("");                                                  // IF IND-SEX < 0 MOVE SPACES TO HV-SEX END-IF
        }
        if (dto.getHV_ZIP() == null) {
            dto.setHV_ZIP("");                                                  // IF IND-ZIP < 0 MOVE SPACES TO HV-ZIP END-IF
        }
        if (dto.getHV_ADDR() == null) {
            dto.setHV_ADDR("");                                                 // IF IND-ADDR < 0 MOVE SPACES TO HV-ADDR END-IF
        }
        if (dto.getHV_PHONE() == null) {
            dto.setHV_PHONE("");                                                // IF IND-PHONE < 0 MOVE SPACES TO HV-PHONE END-IF
        }
        if (dto.getHV_EMAIL() == null) {
            dto.setHV_EMAIL("");                                                // IF IND-EMAIL < 0 MOVE SPACES TO HV-EMAIL END-IF
        }
        if (dto.getHV_JOB() == null) {
            dto.setHV_JOB("");                                                  // IF IND-JOB < 0 MOVE SPACES TO HV-JOB END-IF
        }

        PDBCONService.DB_DISCONNECT();                                         // PERFORM DB-DISCONNECT
        BUILD_JSON(dto);                                                       // PERFORM BUILD-JSON
        CGIRESPService cGIRESPService = new CGIRESPService(dto.getRESP_BUF().toString());  // CALL "CGIRESP" USING RESP
        System.exit(0);                                                        // STOP RUN
    }

    // BUILD-JSON.
    private void BUILD_JSON(HOLDINGSDto dto) {
        dto.setRESP_PTR(1);                                                     // MOVE 1 TO RESP-PTR
        dto.setRESP_BUF(new StringBuilder());                                   // MOVE SPACES TO RESP-BUF
        dto.setWK_KOUZA_Z(String.format("%07d", dto.getHV_KOUZA()));           // MOVE HV-KOUZA TO WK-KOUZA-Z

        dto.getRESP_BUF().append("{\"ok\":true,\"holdings\":[{\"kouza\":\"");  // STRING '{"ok":true,"holdings":[{"kouza":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getWK_KOUZA_Z());                          // WK-KOUZA-Z DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"branch\":\"");                         // '","branch":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_BR()));                   // FUNCTION TRIM(HV-BR) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"meigiKanji\":\"");                      // '","meigiKanji":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_KANJI()));                // FUNCTION TRIM(HV-KANJI) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"shubetsu\":\"");                       // '","shubetsu":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getHV_SHU());                             // HV-SHU DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"type\":\"");                           // '","type":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_TYPE()));                 // FUNCTION TRIM(HV-TYPE) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"joutai\":\"");                         // '","joutai":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getHV_JOU());                             // HV-JOU DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"isPrimary\":\"");                      // '","isPrimary":"' DELIMITED SIZE
        dto.getRESP_BUF().append(dto.getHV_PRIM());                            // HV-PRIM DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"zandaka\":");                          // '","zandaka":' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (첫 번째 STRING)

        dto.getRESP_BUF().append(NumFmt.trim(dto.getHV_ZAN()));                // MOVE HV-ZAN TO WK-NUM11 / PERFORM FMT-NUM / FUNCTION TRIM(NUM-STR) DELIMITED SIZE
        dto.getRESP_BUF().append(",\"birth\":\"");                            // ',"birth":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_BIRTH()));                // FUNCTION TRIM(HV-BIRTH) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"sex\":\"");                            // '","sex":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_SEX()));                  // FUNCTION TRIM(HV-SEX) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"zip\":\"");                            // '","zip":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_ZIP()));                  // FUNCTION TRIM(HV-ZIP) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"addr\":\"");                           // '","addr":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_ADDR()));                 // FUNCTION TRIM(HV-ADDR) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"phone\":\"");                          // '","phone":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_PHONE()));                // FUNCTION TRIM(HV-PHONE) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"email\":\"");                          // '","email":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_EMAIL()));                // FUNCTION TRIM(HV-EMAIL) DELIMITED SIZE
        dto.getRESP_BUF().append("\",\"job\":\"");                            // '","job":"' DELIMITED SIZE
        dto.getRESP_BUF().append(Cobol.TRIM(dto.getHV_JOB()));                  // FUNCTION TRIM(HV-JOB) DELIMITED SIZE
        dto.getRESP_BUF().append("\"}]}");                                    // '"}]}' DELIMITED SIZE
        dto.setRESP_PTR(dto.getRESP_BUF().length() + 1);                       // WITH POINTER RESP-PTR (두 번째 STRING)
        dto.setRESP_LEN(dto.getRESP_PTR() - 1);                                // SUBTRACT 1 FROM RESP-PTR GIVING RESP-LEN
    }
}
