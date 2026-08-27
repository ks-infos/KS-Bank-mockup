package com.ksbank.minibank.strict.online.dao;

import org.apache.ibatis.annotations.Mapper;
import com.ksbank.minibank.strict.online.dto.ZANDAKADto;

@Mapper
public interface ZANDAKADao {

    // EXEC SQL SELECT MEIGI_KANJI, MEIGI_KANA, SHUBETSU, ZANDAKA, JOUTAI
    //     INTO :HV-KANJI, :HV-KANA, :HV-SHU, :HV-ZAN, :HV-JOU
    //     FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    ZANDAKADto select_01(ZANDAKADto dto);
}
