package com.ksbank.minibank.strict.online.dao;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.ksbank.minibank.strict.online.dto.CLOANDto;
import com.ksbank.minibank.strict.online.dto.LOANDto;

@Mapper
public interface LOANDao {

    // EXEC SQL DECLARE C-LOAN CURSOR FOR ... / EXEC SQL OPEN C-LOAN END-EXEC
    // / EXEC SQL FETCH C-LOAN INTO :C-ID,:C-PRIN,:C-BAL,:C-METHOD,:C-YEARS END-EXEC
    List<CLOANDto> select_01(LOANDto dto);

    // EXEC SQL SELECT NVL(SUM(BALANCE),0) INTO :HV-USED FROM LOAN_ASIS
    //     WHERE STATUS = RTRIM(:HV-ACT) AND KOUZA_NO = :HV-KOUZA END-EXEC
    long select_02(LOANDto dto);

    // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    long select_03(LOANDto dto);

    // EXEC SQL SELECT SEQ_LOAN_ASIS.NEXTVAL, SEQ_TORIHIKI.NEXTVAL
    //     INTO :HV-LOANID, :HV-TID FROM DUAL END-EXEC
    LOANDto select_04(LOANDto dto);

    // EXEC SQL INSERT INTO LOAN_ASIS (LOAN_ID, KOUZA_NO, PRINCIPAL, BALANCE,
    //     METHOD, TERM_YEARS, RATE, STATUS) VALUES (:HV-LOANID, :HV-KOUZA,
    //     :HV-AMT, :HV-BAL, :HV-METHOD, :HV-YEARS, 2.5, RTRIM(:HV-ACT)) END-EXEC
    int insert_01(LOANDto dto);

    // EXEC SQL SELECT ZANDAKA INTO :HV-ZAN FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    long select_05(LOANDto dto);

    // EXEC SQL UPDATE KOUZA SET ZANDAKA = :HV-ZAN WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    int update_01(LOANDto dto);

    // EXEC SQL INSERT INTO TORIHIKI (TORIHIKI_ID, KOUZA_NO, TORIHIKI_DT,
    //     TORIHIKI_KBN, KINGAKU, AITE_KOUZA, TESURYO, TEKIYOU) VALUES
    //     (:HV-TID, :HV-KOUZA, :HV-DT, '1', :HV-AMT, NULL, NULL, NULL) END-EXEC
    int insert_02(LOANDto dto);
}
