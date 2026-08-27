package com.ksbank.minibank.strict.online.db;

/**
 * COBOL copy/PDBCON.cpy (DB-CONNECT / DB-DISCONNECT) 대응.
 *
 * <p>PGM_PHASE3.java(회사 실무 툴 컨벤션) 방식으로 전환 — 이제 스프링이 관리하는
 * 커넥션 풀(HikariCP, application.yml의 spring.datasource.*)이 연결을 대신 처리하므로,
 * COBOL의 EXEC SQL CONNECT/DISCONNECT에 대응하는 실제 코드는 없다(주석/no-op만 남김).
 * {@code PERFORM DB-CONNECT}/{@code PERFORM DB-DISCONNECT}라는 COBOL 문장 자체의 위치는
 * 그대로 호출 지점으로 남겨서 1:1 대응 흔적만 유지한다.
 */
public final class PDBCONService {

    private PDBCONService() {
    }

    /** EXEC SQL CONNECT ... END-EXEC 대응 — 스프링 커넥션 풀이 대신 처리하므로 no-op. */
    public static void DB_CONNECT() {
    }

    /** EXEC SQL COMMIT WORK RELEASE 대응 — 스프링 커넥션 풀이 대신 처리하므로 no-op. */
    public static void DB_DISCONNECT() {
    }
}
