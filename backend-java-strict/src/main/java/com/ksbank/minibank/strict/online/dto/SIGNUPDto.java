package com.ksbank.minibank.strict.online.dto;

/**
 * COBOL SIGNUP.cbl 자신의 WORKING-STORAGE 대응.
 * 필드는 MAIN/BUILD-JSON을 한 줄씩 옮길 때마다 하나씩 채운다.
 */
public class SIGNUPDto {

    // EXEC SQL BEGIN DECLARE SECTION 안의 01 HV-KANJI PIC X(60).
    private String HV_KANJI;
    // 01 HV-KANA PIC X(60).
    private String HV_KANA;
    // 01 HV-BR PIC X(3).
    private String HV_BR;
    // 01 HV-TYPE PIC X(20).
    private String HV_TYPE;
    // 01 HV-PW PIC X(60).
    private String HV_PW;
    // 01 HV-SHU PIC X(1).
    private String HV_SHU;
    // 01 HV-KAI PIC X(8).
    private String HV_KAI;
    // 01 HV-NEWNO PIC 9(7).
    private long HV_NEWNO;

    public String getHV_KANJI() {
        return HV_KANJI;
    }

    public void setHV_KANJI(String HV_KANJI) {
        this.HV_KANJI = HV_KANJI;
    }

    public String getHV_KANA() {
        return HV_KANA;
    }

    public void setHV_KANA(String HV_KANA) {
        this.HV_KANA = HV_KANA;
    }

    public String getHV_BR() {
        return HV_BR;
    }

    public void setHV_BR(String HV_BR) {
        this.HV_BR = HV_BR;
    }

    public String getHV_TYPE() {
        return HV_TYPE;
    }

    public void setHV_TYPE(String HV_TYPE) {
        this.HV_TYPE = HV_TYPE;
    }

    public String getHV_PW() {
        return HV_PW;
    }

    public void setHV_PW(String HV_PW) {
        this.HV_PW = HV_PW;
    }

    public String getHV_SHU() {
        return HV_SHU;
    }

    public void setHV_SHU(String HV_SHU) {
        this.HV_SHU = HV_SHU;
    }

    public String getHV_KAI() {
        return HV_KAI;
    }

    public void setHV_KAI(String HV_KAI) {
        this.HV_KAI = HV_KAI;
    }

    public long getHV_NEWNO() {
        return HV_NEWNO;
    }

    public void setHV_NEWNO(long HV_NEWNO) {
        this.HV_NEWNO = HV_NEWNO;
    }

    // 01 UC-OUT PIC X(60). / UC-INLEN / UC-OUTLEN — UTF2SJIS 변환 작업영역
    private String UC_OUT;
    private int UC_INLEN;
    private int UC_OUTLEN;

    public String getUC_OUT() {
        return UC_OUT;
    }

    public void setUC_OUT(String UC_OUT) {
        this.UC_OUT = UC_OUT;
    }

    public int getUC_INLEN() {
        return UC_INLEN;
    }

    public void setUC_INLEN(int UC_INLEN) {
        this.UC_INLEN = UC_INLEN;
    }

    public int getUC_OUTLEN() {
        return UC_OUTLEN;
    }

    public void setUC_OUTLEN(int UC_OUTLEN) {
        this.UC_OUTLEN = UC_OUTLEN;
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
    // WCGI.cpy WK-EDIT — 01 WK-KOUZA-Z (HV-NEWNO 편집용)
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
