package com.ksbank.minibank.strict.online.loan;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.ksbank.minibank.strict.online.dto.LOANDto;

@RestController
public class LOANController {

    private final LOANService loanService;

    public LOANController(LOANService loanService) {
        this.loanService = loanService;
    }

    @RequestMapping(value = "/api/loan", method = {RequestMethod.GET, RequestMethod.POST})
    public void loan() {
        LOANDto dto = new LOANDto();
        loanService.MAIN(dto);
    }
}
