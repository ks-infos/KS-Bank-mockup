package com.ksbank.minibank.strict.online.dao;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.ksbank.minibank.strict.online.dto.MEISAIDto;
import com.ksbank.minibank.strict.online.dto.MEISAIRowDto;

@Mapper
public interface MEISAIDao {

    // EXEC SQL SELECT COUNT(*) INTO :HV-CNT FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    long select_01(MEISAIDto dto);

    // EXEC SQL SELECT ZANDAKA INTO :HV-ZAN FROM KOUZA WHERE KOUZA_NO = :HV-KOUZA END-EXEC
    long select_02(MEISAIDto dto);

    // EXEC SQL DECLARE C-MEISAI CURSOR FOR SELECT TORIHIKI_DT, TORIHIKI_KBN,
    //     KINGAKU, NVL(TESURYO,0), TEKIYOU, NVL(AITE_KOUZA,0) FROM TORIHIKI
    //     WHERE KOUZA_NO = :HV-KOUZA ORDER BY TORIHIKI_DT ASC, TORIHIKI_ID ASC END-EXEC
    // / EXEC SQL OPEN C-MEISAI END-EXEC / EXEC SQL FETCH C-MEISAI INTO ... END-EXEC
    // (PERFORM UNTIL SQLCODE NOT=0 OR N>=1000 → LIMIT 1000으로 반영)
    List<MEISAIRowDto> select_03(MEISAIDto dto);
}
