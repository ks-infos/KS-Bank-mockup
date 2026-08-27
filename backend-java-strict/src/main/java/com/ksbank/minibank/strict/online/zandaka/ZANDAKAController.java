package com.ksbank.minibank.strict.online.zandaka;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.ksbank.minibank.strict.online.dto.ZANDAKADto;

@RestController
public class ZANDAKAController {

    private final ZANDAKAService zandakaService;

    public ZANDAKAController(ZANDAKAService zandakaService) {
        this.zandakaService = zandakaService;
    }

    @RequestMapping(value = "/api/zandaka", method = {RequestMethod.GET, RequestMethod.POST})
    public void zandaka() {
        ZANDAKADto dto = new ZANDAKADto();
        zandakaService.MAIN(dto);
    }
}
