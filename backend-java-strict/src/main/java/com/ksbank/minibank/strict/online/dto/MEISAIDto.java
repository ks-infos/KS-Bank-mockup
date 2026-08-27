package com.ksbank.minibank.strict.online.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * COBOL MEISAI.cbl 자신의 WORKING-STORAGE 대응.
 * 필드는 MAIN/CALC-DELTA/READ-FILTERS/NORM-FROM/NORM-TO/BUILD-JSON/EMIT-ROW를
 * 한 줄씩 옮길 때마다 하나씩 채운다.
 */
public class MEISAIDto {

    // 01 WK-FILT-KBN PIC X(1) VALUE 'A'.
    private String WK_FILT_KBN = "A";
    // 01 WK-FROM PIC X(8) VALUE SPACES.
    private String WK_FROM = "";
    // 01 WK-TO PIC X(8) VALUE SPACES.
    private String WK_TO = "";
    // 01 WK-SUM PIC S9(13) VALUE 0.
    private long WK_SUM;
    // 01 WK-RUN PIC S9(13) VALUE 0.
    private long WK_RUN;
    // 01 WK-DELTA PIC S9(13) VALUE 0. — CALC-DELTA의 결과
    private long WK_DELTA;
    // 01 WK-OPENING PIC S9(13) VALUE 0.
    private long WK_OPENING;
    // 01 FIRST-ROW PIC X(1) VALUE 'Y'.
    private String FIRST_ROW = "Y";
    // 01 ROWS-TBL. 05 RW OCCURS 1000 TIMES — MEISAIRowDto 리스트로 표현
    private List<MEISAIRowDto> ROWS_TBL = new ArrayList<>();

    public String getWK_FILT_KBN() {
        return WK_FILT_KBN;
    }

    public void setWK_FILT_KBN(String WK_FILT_KBN) {
        this.WK_FILT_KBN = WK_FILT_KBN;
    }

    public String getWK_FROM() {
        return WK_FROM;
    }

    public void setWK_FROM(String WK_FROM) {
        this.WK_FROM = WK_FROM;
    }

    public String getWK_TO() {
        return WK_TO;
    }

    public void setWK_TO(String WK_TO) {
        this.WK_TO = WK_TO;
    }

    public long getWK_SUM() {
        return WK_SUM;
    }

    public void setWK_SUM(long WK_SUM) {
        this.WK_SUM = WK_SUM;
    }

    public long getWK_RUN() {
        return WK_RUN;
    }

    public void setWK_RUN(long WK_RUN) {
        this.WK_RUN = WK_RUN;
    }

    public long getWK_DELTA() {
        return WK_DELTA;
    }

    public void setWK_DELTA(long WK_DELTA) {
        this.WK_DELTA = WK_DELTA;
    }

    public long getWK_OPENING() {
        return WK_OPENING;
    }

    public void setWK_OPENING(long WK_OPENING) {
        this.WK_OPENING = WK_OPENING;
    }

    public String getFIRST_ROW() {
        return FIRST_ROW;
    }

    public void setFIRST_ROW(String FIRST_ROW) {
        this.FIRST_ROW = FIRST_ROW;
    }

    public List<MEISAIRowDto> getROWS_TBL() {
        return ROWS_TBL;
    }

    public void setROWS_TBL(List<MEISAIRowDto> ROWS_TBL) {
        this.ROWS_TBL = ROWS_TBL;
    }

    // EXEC SQL BEGIN DECLARE SECTION 안의 01 HV-KOUZA PIC 9(7).
    private long HV_KOUZA;
    // 01 HV-KBN PIC X(01). — CALC-DELTA가 읽는 공유 작업영역
    private String HV_KBN;
    // 01 HV-KIN PIC S9(11).
    private long HV_KIN;
    // 01 HV-TES PIC S9(05).
    private long HV_TES;
    // 01 HV-ZAN PIC S9(11).
    private long HV_ZAN;
    // 01 HV-CNT PIC 9(9).
    private long HV_CNT;

    public long getHV_KOUZA() {
        return HV_KOUZA;
    }

    public void setHV_KOUZA(long HV_KOUZA) {
        this.HV_KOUZA = HV_KOUZA;
    }

    public String getHV_KBN() {
        return HV_KBN;
    }

    public void setHV_KBN(String HV_KBN) {
        this.HV_KBN = HV_KBN;
    }

    public long getHV_KIN() {
        return HV_KIN;
    }

    public void setHV_KIN(long HV_KIN) {
        this.HV_KIN = HV_KIN;
    }

    public long getHV_TES() {
        return HV_TES;
    }

    public void setHV_TES(long HV_TES) {
        this.HV_TES = HV_TES;
    }

    public long getHV_ZAN() {
        return HV_ZAN;
    }

    public void setHV_ZAN(long HV_ZAN) {
        this.HV_ZAN = HV_ZAN;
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
