package com.ksbank.minibank.strict.online.dao;

import org.apache.ibatis.annotations.Mapper;
import com.ksbank.minibank.strict.online.dto.HOLDINGSDto;

@Mapper
public interface HOLDINGSDao {

    // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    long select_01(HOLDINGSDto dto);

    // EXEC SQL SELECT K.MEIGI_KANJI, K.SHUBETSU, K.ZANDAKA, K.JOUTAI,
    //     X.ACCT_TYPE, X.BRANCH_CODE, X.IS_PRIMARY, X.BIRTH, X.SEX, X.ZIP,
    //     X.ADDR, X.PHONE, X.EMAIL, X.JOB
    //     INTO :HV-KANJI, :HV-SHU, :HV-ZAN, :HV-JOU, :HV-TYPE, :HV-BR,
    //     :HV-PRIM, :HV-BIRTH:IND-BIRTH, :HV-SEX:IND-SEX, :HV-ZIP:IND-ZIP,
    //     :HV-ADDR:IND-ADDR, :HV-PHONE:IND-PHONE, :HV-EMAIL:IND-EMAIL, :HV-JOB:IND-JOB
    //     FROM KOUZA K, KOUZA_EXT X WHERE ... END-EXEC
    HOLDINGSDto select_02(HOLDINGSDto dto);
}
