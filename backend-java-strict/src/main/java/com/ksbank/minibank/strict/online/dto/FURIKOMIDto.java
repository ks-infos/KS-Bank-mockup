package com.ksbank.minibank.strict.online.dto;

/**
 * COBOL FURIKOMI.cbl 자신의 WORKING-STORAGE 대응.
 * 필드는 MAIN/MAKE-RCPT/BUILD-JSON을 한 줄씩 옮길 때마다 하나씩 채운다.
 */
public class FURIKOMIDto {

    // 01 RCPT PIC X(20). — MAKE-RCPT에서 채우고 BUILD-JSON에서 읽으므로(단락 간 공유) dto 필드로 둠
    private String RCPT;
    // 01 WK-FOUND PIC X(1) VALUE 'N'.
    private String WK_FOUND = "N";
    // 01 WK-AITE-CNT PIC 9(1) VALUE 0.
    private long WK_AITE_CNT;

    public String getRCPT() {
        return RCPT;
    }

    public void setRCPT(String RCPT) {
        this.RCPT = RCPT;
    }

    public String getWK_FOUND() {
        return WK_FOUND;
    }

    public void setWK_FOUND(String WK_FOUND) {
        this.WK_FOUND = WK_FOUND;
    }

    public long getWK_AITE_CNT() {
        return WK_AITE_CNT;
    }

    public void setWK_AITE_CNT(long WK_AITE_CNT) {
        this.WK_AITE_CNT = WK_AITE_CNT;
    }

    // EXEC SQL BEGIN DECLARE SECTION 안의 01 HV-KOUZA PIC 9(7).
    private long HV_KOUZA;
    // 01 HV-AITE PIC 9(7).
    private long HV_AITE;
    // 01 HV-AMT PIC S9(11).
    private long HV_AMT;
    // 01 HV-FEE PIC S9(05) VALUE 110.
    private long HV_FEE = 110;
    // 01 HV-TOTAL PIC S9(11).
    private long HV_TOTAL;
    // 01 HV-ZAN PIC S9(11).
    private long HV_ZAN;
    // 01 HV-AZAN PIC S9(11).
    private long HV_AZAN;
    // 01 HV-JOU PIC X(1).
    private String HV_JOU;
    // 01 HV-DT PIC X(14).
    private String HV_DT;
    // 01 HV-TID PIC 9(12).
    private long HV_TID;
    // 01 HV-TID2 PIC 9(12).
    private long HV_TID2;
    // 01 HV-RSEQ PIC 9(9).
    private long HV_RSEQ;
    // 01 HV-CNT PIC 9(9).
    private long HV_CNT;

    public long getHV_KOUZA() {
        return HV_KOUZA;
    }

    public void setHV_KOUZA(long HV_KOUZA) {
        this.HV_KOUZA = HV_KOUZA;
    }

    public long getHV_AITE() {
        return HV_AITE;
    }

    public void setHV_AITE(long HV_AITE) {
        this.HV_AITE = HV_AITE;
    }

    public long getHV_AMT() {
        return HV_AMT;
    }

    public void setHV_AMT(long HV_AMT) {
        this.HV_AMT = HV_AMT;
    }

    public long getHV_FEE() {
        return HV_FEE;
    }

    public void setHV_FEE(long HV_FEE) {
        this.HV_FEE = HV_FEE;
    }

    public long getHV_TOTAL() {
        return HV_TOTAL;
    }

    public void setHV_TOTAL(long HV_TOTAL) {
        this.HV_TOTAL = HV_TOTAL;
    }

    public long getHV_ZAN() {
        return HV_ZAN;
    }

    public void setHV_ZAN(long HV_ZAN) {
        this.HV_ZAN = HV_ZAN;
    }

    public long getHV_AZAN() {
        return HV_AZAN;
    }

    public void setHV_AZAN(long HV_AZAN) {
        this.HV_AZAN = HV_AZAN;
    }

    public String getHV_JOU() {
        return HV_JOU;
    }

    public void setHV_JOU(String HV_JOU) {
        this.HV_JOU = HV_JOU;
    }

    public String getHV_DT() {
        return HV_DT;
    }

    public void setHV_DT(String HV_DT) {
        this.HV_DT = HV_DT;
    }

    public long getHV_TID() {
        return HV_TID;
    }

    public void setHV_TID(long HV_TID) {
        this.HV_TID = HV_TID;
    }

    public long getHV_TID2() {
        return HV_TID2;
    }

    public void setHV_TID2(long HV_TID2) {
        this.HV_TID2 = HV_TID2;
    }

    public long getHV_RSEQ() {
        return HV_RSEQ;
    }

    public void setHV_RSEQ(long HV_RSEQ) {
        this.HV_RSEQ = HV_RSEQ;
    }

    public long getHV_CNT() {
        return HV_CNT;
    }

    public void setHV_CNT(long HV_CNT) {
        this.HV_CNT = HV_CNT;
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
    // WCGI.cpy WK-EDIT — 01 WK-KOUZA-Z (HV-KOUZA/HV-AITE 편집용, 재사용됨)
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
