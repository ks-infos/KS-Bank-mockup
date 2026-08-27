package com.ksbank.minibank.strict.online.dto;

/**
 * COBOL MEISAI.cbl {@code ROWS-TBL}(OCCURS 1000)의 한 행({@code RW}) 대응.
 * 커서 FETCH가 6개 필드(DT/KBN/KIN/TES/TEK/AITE)를 채우고,
 * AFTER는 이후 잔액 계산 루프에서 별도로 채워진다(가변 필드).
 */
public class MEISAIRowDto {

    // 10 RW-DT PIC X(14).
    private String RW_DT;
    // 10 RW-KBN PIC X(01).
    private String RW_KBN;
    // 10 RW-KIN PIC S9(11).
    private long RW_KIN;
    // 10 RW-TES PIC S9(05).
    private long RW_TES;
    // 10 RW-TEK PIC X(80). — NULL 가능(적요 미입력)
    private String RW_TEK;
    // 10 RW-AFTER PIC S9(11). — 나중 계산 루프에서 채움
    private long RW_AFTER;
    // 10 RW-AITE PIC S9(7).
    private long RW_AITE;

    public String getRW_DT() {
        return RW_DT;
    }

    public void setRW_DT(String RW_DT) {
        this.RW_DT = RW_DT;
    }

    public String getRW_KBN() {
        return RW_KBN;
    }

    public void setRW_KBN(String RW_KBN) {
        this.RW_KBN = RW_KBN;
    }

    public long getRW_KIN() {
        return RW_KIN;
    }

    public void setRW_KIN(long RW_KIN) {
        this.RW_KIN = RW_KIN;
    }

    public long getRW_TES() {
        return RW_TES;
    }

    public void setRW_TES(long RW_TES) {
        this.RW_TES = RW_TES;
    }

    public String getRW_TEK() {
        return RW_TEK;
    }

    public void setRW_TEK(String RW_TEK) {
        this.RW_TEK = RW_TEK;
    }

    public long getRW_AFTER() {
        return RW_AFTER;
    }

    public void setRW_AFTER(long RW_AFTER) {
        this.RW_AFTER = RW_AFTER;
    }

    public long getRW_AITE() {
        return RW_AITE;
    }

    public void setRW_AITE(long RW_AITE) {
        this.RW_AITE = RW_AITE;
    }
}
