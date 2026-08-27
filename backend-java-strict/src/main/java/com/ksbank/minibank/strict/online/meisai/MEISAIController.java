package com.ksbank.minibank.strict.online.meisai;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.ksbank.minibank.strict.online.dto.MEISAIDto;

@RestController
public class MEISAIController {

    private final MEISAIService meisaiService;

    public MEISAIController(MEISAIService meisaiService) {
        this.meisaiService = meisaiService;
    }

    @RequestMapping(value = "/api/meisai", method = RequestMethod.GET)
    public void meisai() {
        MEISAIDto dto = new MEISAIDto();
        meisaiService.MAIN(dto);
    }
}
