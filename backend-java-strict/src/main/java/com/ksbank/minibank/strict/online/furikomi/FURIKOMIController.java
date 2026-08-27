package com.ksbank.minibank.strict.online.furikomi;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.ksbank.minibank.strict.online.dto.FURIKOMIDto;

@RestController
public class FURIKOMIController {

    private final FURIKOMIService furikomiService;

    public FURIKOMIController(FURIKOMIService furikomiService) {
        this.furikomiService = furikomiService;
    }

    @RequestMapping(value = "/api/furikomi", method = RequestMethod.POST)
    public void furikomi() {
        FURIKOMIDto dto = new FURIKOMIDto();
        furikomiService.MAIN(dto);
    }
}
