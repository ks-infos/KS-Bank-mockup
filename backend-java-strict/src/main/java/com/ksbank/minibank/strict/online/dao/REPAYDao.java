package com.ksbank.minibank.strict.online.dao;

import org.apache.ibatis.annotations.Mapper;
import com.ksbank.minibank.strict.online.dto.REPAYDto;

@Mapper
public interface REPAYDao {

    // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM LOAN_ASIS
    //     WHERE LOAN_ID = :HV-LOANID AND STATUS = RTRIM(:HV-ACT) END-EXEC
    long select_01(REPAYDto dto);

    // EXEC SQL SELECT BALANCE, RATE, KOUZA_NO INTO :HV-BAL, :HV-RATE, :HV-KOUZA
    //     FROM LOAN_ASIS WHERE LOAN_ID = :HV-LOANID END-EXEC
    REPAYDto select_02(REPAYDto dto);

    // EXEC SQL SELECT ZANDAKA INTO :HV-ZAN FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    long select_03(REPAYDto dto);

    // EXEC SQL UPDATE KOUZA SET ZANDAKA = :HV-ZAN WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    int update_01(REPAYDto dto);

    // EXEC SQL UPDATE LOAN_ASIS SET BALANCE = 0, STATUS = RTRIM(:HV-CLST),
    //     CLOSED_DATE = TRUNC(SYSDATE) WHERE LOAN_ID = :HV-LOANID END-EXEC (완제 시)
    int update_02(REPAYDto dto);

    // EXEC SQL UPDATE LOAN_ASIS SET BALANCE = :HV-NEWBAL
    //     WHERE LOAN_ID = :HV-LOANID END-EXEC (일부 상환 시)
    int update_03(REPAYDto dto);

    // EXEC SQL SELECT SEQ_REPAY_ASIS.NEXTVAL INTO :HV-REPID FROM DUAL END-EXEC
    long select_04(REPAYDto dto);

    // EXEC SQL INSERT INTO LOAN_REPAY_ASIS (REPAY_ID, LOAN_ID, PRINCIPAL,
    //     INTEREST, FEE, TOTAL) VALUES (:HV-REPID, :HV-LOANID, :HV-PRIN,
    //     :HV-INT, :HV-FEE, :HV-TOTAL) END-EXEC
    int insert_01(REPAYDto dto);
}
