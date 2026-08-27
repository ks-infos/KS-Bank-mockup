package com.ksbank.minibank.strict.online.holdings;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.ksbank.minibank.strict.online.dto.HOLDINGSDto;

@RestController
public class HOLDINGSController {

    private final HOLDINGSService holdingsService;

    public HOLDINGSController(HOLDINGSService holdingsService) {
        this.holdingsService = holdingsService;
    }

    @RequestMapping(value = "/api/holdings", method = {RequestMethod.GET, RequestMethod.POST})
    public void holdings() {
        HOLDINGSDto dto = new HOLDINGSDto();
        holdingsService.MAIN(dto);
    }
}
