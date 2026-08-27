package com.ksbank.minibank.strict.online.dto;

/**
 * COBOL LOAN.cbl 자신의 WORKING-STORAGE 대응.
 * 필드는 MAIN/DO-LIST/EMIT-LOAN/DO-APPLY를 한 줄씩 옮길 때마다 하나씩 채운다.
 */
public class LOANDto {

    // 01 FIRST-ROW PIC X(1) VALUE 'Y'.
    private String FIRST_ROW = "Y";
    // 01 LOAN-AVAIL PIC S9(11) VALUE 3000000.
    private long LOAN_AVAIL = 3000000;

    public String getFIRST_ROW() {
        return FIRST_ROW;
    }

    public void setFIRST_ROW(String FIRST_ROW) {
        this.FIRST_ROW = FIRST_ROW;
    }

    public long getLOAN_AVAIL() {
        return LOAN_AVAIL;
    }

    public void setLOAN_AVAIL(long LOAN_AVAIL) {
        this.LOAN_AVAIL = LOAN_AVAIL;
    }

    // EXEC SQL BEGIN DECLARE SECTION 안의 01 HV-KOUZA PIC 9(7).
    private long HV_KOUZA;
    // 01 HV-AMT PIC S9(11).
    private long HV_AMT;
    // 01 HV-BAL PIC S9(11).
    private long HV_BAL;
    // 01 HV-ZAN PIC S9(11).
    private long HV_ZAN;
    // 01 HV-METHOD PIC X(1).
    private String HV_METHOD;
    // 01 HV-YEARS PIC 9(3).
    private long HV_YEARS;
    // 01 HV-LOANID PIC 9(12).
    private long HV_LOANID;
    // 01 HV-USED PIC S9(13).
    private long HV_USED;
    // 01 HV-DT PIC X(14).
    private String HV_DT;
    // 01 HV-TID PIC 9(12).
    private long HV_TID;
    // 01 HV-CNT PIC 9(9).
    private long HV_CNT;
    // 01 HV-ACT PIC X(10) VALUE 'ACTIVE'.
    private String HV_ACT = "ACTIVE";

    public long getHV_KOUZA() {
        return HV_KOUZA;
    }

    public void setHV_KOUZA(long HV_KOUZA) {
        this.HV_KOUZA = HV_KOUZA;
    }

    public long getHV_AMT() {
        return HV_AMT;
    }

    public void setHV_AMT(long HV_AMT) {
        this.HV_AMT = HV_AMT;
    }

    public long getHV_BAL() {
        return HV_BAL;
    }

    public void setHV_BAL(long HV_BAL) {
        this.HV_BAL = HV_BAL;
    }

    public long getHV_ZAN() {
        return HV_ZAN;
    }

    public void setHV_ZAN(long HV_ZAN) {
        this.HV_ZAN = HV_ZAN;
    }

    public String getHV_METHOD() {
        return HV_METHOD;
    }

    public void setHV_METHOD(String HV_METHOD) {
        this.HV_METHOD = HV_METHOD;
    }

    public long getHV_YEARS() {
        return HV_YEARS;
    }

    public void setHV_YEARS(long HV_YEARS) {
        this.HV_YEARS = HV_YEARS;
    }

    public long getHV_LOANID() {
        return HV_LOANID;
    }

    public void setHV_LOANID(long HV_LOANID) {
        this.HV_LOANID = HV_LOANID;
    }

    public long getHV_USED() {
        return HV_USED;
    }

    public void setHV_USED(long HV_USED) {
        this.HV_USED = HV_USED;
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

    public long getHV_CNT() {
        return HV_CNT;
    }

    public void setHV_CNT(long HV_CNT) {
        this.HV_CNT = HV_CNT;
    }

    public String getHV_ACT() {
        return HV_ACT;
    }

    public void setHV_ACT(String HV_ACT) {
        this.HV_ACT = HV_ACT;
    }

    // 01 C-ID PIC 9(12). ~ 01 C-YEARS PIC 9(3). — 커서 1행 작업영역(EMIT-LOAN에서 읽음)
    private long C_ID;
    private long C_PRIN;
    private long C_BAL;
    private String C_METHOD;
    private long C_YEARS;

    public long getC_ID() {
        return C_ID;
    }

    public void setC_ID(long C_ID) {
        this.C_ID = C_ID;
    }

    public long getC_PRIN() {
        return C_PRIN;
    }

    public void setC_PRIN(long C_PRIN) {
        this.C_PRIN = C_PRIN;
    }

    public long getC_BAL() {
        return C_BAL;
    }

    public void setC_BAL(long C_BAL) {
        this.C_BAL = C_BAL;
    }

    public String getC_METHOD() {
        return C_METHOD;
    }

    public void setC_METHOD(String C_METHOD) {
        this.C_METHOD = C_METHOD;
    }

    public long getC_YEARS() {
        return C_YEARS;
    }

    public void setC_YEARS(long C_YEARS) {
        this.C_YEARS = C_YEARS;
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
