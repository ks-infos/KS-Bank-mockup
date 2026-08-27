package com.ksbank.minibank.strict.online.repay;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.ksbank.minibank.strict.online.dto.REPAYDto;

@RestController
public class REPAYController {

    private final REPAYService repayService;

    public REPAYController(REPAYService repayService) {
        this.repayService = repayService;
    }

    @RequestMapping(value = "/api/repay", method = RequestMethod.POST)
    public void repay() {
        REPAYDto dto = new REPAYDto();
        repayService.MAIN(dto);
    }
}
