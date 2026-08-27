package com.ksbank.minibank.strict.online.dao;

import org.apache.ibatis.annotations.Mapper;
import com.ksbank.minibank.strict.online.dto.SIGNUPDto;

@Mapper
public interface SIGNUPDao {

    // EXEC SQL SELECT SEQ_KOUZA_DYN.NEXTVAL INTO :HV-NEWNO FROM DUAL END-EXEC
    long select_01(SIGNUPDto dto);

    // EXEC SQL INSERT INTO KOUZA (KOUZA_NO, MEIGI_KANJI, MEIGI_KANA, SHUBETSU,
    //     ZANDAKA, KAISETSU_BI, JOUTAI) VALUES (:HV-NEWNO, RTRIM(:HV-KANJI),
    //     RTRIM(:HV-KANA), :HV-SHU, 0, :HV-KAI, '0') END-EXEC
    int insert_01(SIGNUPDto dto);

    // EXEC SQL INSERT INTO KOUZA_EXT (KOUZA_NO, BRANCH_CODE, ACCT_TYPE,
    //     PASSWORD, IS_PRIMARY) VALUES (:HV-NEWNO, RTRIM(:HV-BR),
    //     RTRIM(:HV-TYPE), RTRIM(:HV-PW), 'N') END-EXEC
    int insert_02(SIGNUPDto dto);
}
