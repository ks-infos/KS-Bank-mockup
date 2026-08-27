package com.ksbank.minibank.strict.online.dto;

/**
 * LOAN.cbl {@code DECLARE C-LOAN CURSOR} 대응 — FETCH INTO 절에 있는 필드만 담는
 * 커서 1행 대응 Dto(NOTICE.cbl의 CNOTICEDto와 같은 결).
 */
public class CLOANDto {

    // FETCH ... INTO :C-ID
    private long C_ID;
    // FETCH ... INTO :C-PRIN
    private long C_PRIN;
    // FETCH ... INTO :C-BAL
    private long C_BAL;
    // FETCH ... INTO :C-METHOD
    private String C_METHOD;
    // FETCH ... INTO :C-YEARS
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
}
