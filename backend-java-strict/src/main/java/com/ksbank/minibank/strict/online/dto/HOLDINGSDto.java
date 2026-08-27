package com.ksbank.minibank.strict.online.dto;

/**
 * COBOL HOLDINGS.cbl 자신의 WORKING-STORAGE 대응.
 * 필드는 MAIN/BUILD-JSON을 한 줄씩 옮길 때마다 하나씩 채운다.
 *
 * <p>COBOL의 NULL 인디케이터(:HV-BIRTH:IND-BIRTH)는 별도 IND_* 필드 없이,
 * MyBatis가 NULL 컬럼을 자동으로 null로 매핑해주는 것을 그대로 신호로 쓴다
 * (IF IND-x &lt; 0 ↔ if (field == null)).
 */
public class HOLDINGSDto {

    // EXEC SQL BEGIN DECLARE SECTION 안의 01 HV-KOUZA PIC 9(7).
    private long HV_KOUZA;

    public long getHV_KOUZA() {
        return HV_KOUZA;
    }

    public void setHV_KOUZA(long HV_KOUZA) {
        this.HV_KOUZA = HV_KOUZA;
    }

    // 01 HV-KANJI PIC X(40).
    private String HV_KANJI;
    // 01 HV-SHU PIC X(1).
    private String HV_SHU;
    // 01 HV-TYPE PIC X(20).
    private String HV_TYPE;
    // 01 HV-ZAN PIC S9(11).
    private long HV_ZAN;
    // 01 HV-JOU PIC X(1).
    private String HV_JOU;
    // 01 HV-BR PIC X(3).
    private String HV_BR;
    // 01 HV-PRIM PIC X(1).
    private String HV_PRIM;
    // 01 HV-CNT PIC 9(9).
    private long HV_CNT;

    public String getHV_KANJI() {
        return HV_KANJI;
    }

    public void setHV_KANJI(String HV_KANJI) {
        this.HV_KANJI = HV_KANJI;
    }

    public String getHV_SHU() {
        return HV_SHU;
    }

    public void setHV_SHU(String HV_SHU) {
        this.HV_SHU = HV_SHU;
    }

    public String getHV_TYPE() {
        return HV_TYPE;
    }

    public void setHV_TYPE(String HV_TYPE) {
        this.HV_TYPE = HV_TYPE;
    }

    public long getHV_ZAN() {
        return HV_ZAN;
    }

    public void setHV_ZAN(long HV_ZAN) {
        this.HV_ZAN = HV_ZAN;
    }

    public String getHV_JOU() {
        return HV_JOU;
    }

    public void setHV_JOU(String HV_JOU) {
        this.HV_JOU = HV_JOU;
    }

    public String getHV_BR() {
        return HV_BR;
    }

    public void setHV_BR(String HV_BR) {
        this.HV_BR = HV_BR;
    }

    public String getHV_PRIM() {
        return HV_PRIM;
    }

    public void setHV_PRIM(String HV_PRIM) {
        this.HV_PRIM = HV_PRIM;
    }

    public long getHV_CNT() {
        return HV_CNT;
    }

    public void setHV_CNT(long HV_CNT) {
        this.HV_CNT = HV_CNT;
    }

    // 회원정보(KOUZA_EXT 프로필) — 신규 계좌는 미입력이라 NULL 가능
    // 01 HV-BIRTH PIC X(10).
    private String HV_BIRTH;
    // 01 HV-SEX PIC X(6).
    private String HV_SEX;
    // 01 HV-ZIP PIC X(7).
    private String HV_ZIP;
    // 01 HV-ADDR PIC X(200).
    private String HV_ADDR;
    // 01 HV-PHONE PIC X(13).
    private String HV_PHONE;
    // 01 HV-EMAIL PIC X(120).
    private String HV_EMAIL;
    // 01 HV-JOB PIC X(40).
    private String HV_JOB;

    public String getHV_BIRTH() {
        return HV_BIRTH;
    }

    public void setHV_BIRTH(String HV_BIRTH) {
        this.HV_BIRTH = HV_BIRTH;
    }

    public String getHV_SEX() {
        return HV_SEX;
    }

    public void setHV_SEX(String HV_SEX) {
        this.HV_SEX = HV_SEX;
    }

    public String getHV_ZIP() {
        return HV_ZIP;
    }

    public void setHV_ZIP(String HV_ZIP) {
        this.HV_ZIP = HV_ZIP;
    }

    public String getHV_ADDR() {
        return HV_ADDR;
    }

    public void setHV_ADDR(String HV_ADDR) {
        this.HV_ADDR = HV_ADDR;
    }

    public String getHV_PHONE() {
        return HV_PHONE;
    }

    public void setHV_PHONE(String HV_PHONE) {
        this.HV_PHONE = HV_PHONE;
    }

    public String getHV_EMAIL() {
        return HV_EMAIL;
    }

    public void setHV_EMAIL(String HV_EMAIL) {
        this.HV_EMAIL = HV_EMAIL;
    }

    public String getHV_JOB() {
        return HV_JOB;
    }

    public void setHV_JOB(String HV_JOB) {
        this.HV_JOB = HV_JOB;
    }

    // WONLINE.cpy — 01 RESP-BUF
    private StringBuilder RESP_BUF = new StringBuilder();

    public StringBuilder getRESP_BUF() {
        return RESP_BUF;
    }

    public void setRESP_BUF(StringBuilder RESP_BUF) {
        this.RESP_BUF = RESP_BUF;
    }

    // WONLINE.cpy — 01 RESP-PTR
    private int RESP_PTR;
    // WONLINE.cpy — 01 RESP-LEN
    private int RESP_LEN;
    // WCGI.cpy WK-EDIT — 01 WK-KOUZA-Z (HV-KOUZA 편집용)
    private String WK_KOUZA_Z;

    public int getRESP_PTR() {
        return RESP_PTR;
    }

    public void setRESP_PTR(int RESP_PTR) {
        this.RESP_PTR = RESP_PTR;
    }

    public int getRESP_LEN() {
        return RESP_LEN;
    }

    public void setRESP_LEN(int RESP_LEN) {
        this.RESP_LEN = RESP_LEN;
    }

    public String getWK_KOUZA_Z() {
        return WK_KOUZA_Z;
    }

    public void setWK_KOUZA_Z(String WK_KOUZA_Z) {
        this.WK_KOUZA_Z = WK_KOUZA_Z;
    }
}
