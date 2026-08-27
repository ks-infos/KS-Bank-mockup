package com.ksbank.minibank.strict.online.dto;

import java.math.BigDecimal;

/**
 * COBOL REPAY.cbl 자신의 WORKING-STORAGE 대응.
 * 필드는 MAIN/BUILD-JSON을 한 줄씩 옮길 때마다 하나씩 채운다.
 */
public class REPAYDto {

    // 01 WK-CLOSED PIC X(1) VALUE 'N'.
    private String WK_CLOSED = "N";

    public String getWK_CLOSED() {
        return WK_CLOSED;
    }

    public void setWK_CLOSED(String WK_CLOSED) {
        this.WK_CLOSED = WK_CLOSED;
    }

    // EXEC SQL BEGIN DECLARE SECTION 안의 01 HV-LOANID PIC 9(12).
    private long HV_LOANID;
    // 01 HV-PRIN PIC S9(11).
    private long HV_PRIN;
    // 01 HV-BAL PIC S9(11).
    private long HV_BAL;
    // 01 HV-RATE PIC S9(3)V999.
    private BigDecimal HV_RATE;
    // 01 HV-KOUZA PIC 9(7).
    private long HV_KOUZA;
    // 01 HV-INT PIC S9(11).
    private long HV_INT;
    // 01 HV-FEE PIC S9(11) VALUE 550.
    private long HV_FEE = 550;
    // 01 HV-TOTAL PIC S9(11).
    private long HV_TOTAL;
    // 01 HV-ZAN PIC S9(11).
    private long HV_ZAN;
    // 01 HV-NEWBAL PIC S9(11).
    private long HV_NEWBAL;
    // 01 HV-REPID PIC 9(15).
    private long HV_REPID;
    // 01 HV-CNT PIC 9(9).
    private long HV_CNT;
    // 01 HV-ACT PIC X(10) VALUE 'ACTIVE'.
    private String HV_ACT = "ACTIVE";
    // 01 HV-CLST PIC X(10) VALUE 'CLOSED'.
    private String HV_CLST = "CLOSED";

    public long getHV_LOANID() {
        return HV_LOANID;
    }

    public void setHV_LOANID(long HV_LOANID) {
        this.HV_LOANID = HV_LOANID;
    }

    public long getHV_PRIN() {
        return HV_PRIN;
    }

    public void setHV_PRIN(long HV_PRIN) {
        this.HV_PRIN = HV_PRIN;
    }

    public long getHV_BAL() {
        return HV_BAL;
    }

    public void setHV_BAL(long HV_BAL) {
        this.HV_BAL = HV_BAL;
    }

    public BigDecimal getHV_RATE() {
        return HV_RATE;
    }

    public void setHV_RATE(BigDecimal HV_RATE) {
        this.HV_RATE = HV_RATE;
    }

    public long getHV_KOUZA() {
        return HV_KOUZA;
    }

    public void setHV_KOUZA(long HV_KOUZA) {
        this.HV_KOUZA = HV_KOUZA;
    }

    public long getHV_INT() {
        return HV_INT;
    }

    public void setHV_INT(long HV_INT) {
        this.HV_INT = HV_INT;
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

    public long getHV_NEWBAL() {
        return HV_NEWBAL;
    }

    public void setHV_NEWBAL(long HV_NEWBAL) {
        this.HV_NEWBAL = HV_NEWBAL;
    }

    public long getHV_REPID() {
        return HV_REPID;
    }

    public void setHV_REPID(long HV_REPID) {
        this.HV_REPID = HV_REPID;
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

    public String getHV_CLST() {
        return HV_CLST;
    }

    public void setHV_CLST(String HV_CLST) {
        this.HV_CLST = HV_CLST;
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
}
