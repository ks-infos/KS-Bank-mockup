package com.ksbank.minibank.strict.online.signup;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.ksbank.minibank.strict.online.dto.SIGNUPDto;

@RestController
public class SIGNUPController {

    private final SIGNUPService signupService;

    public SIGNUPController(SIGNUPService signupService) {
        this.signupService = signupService;
    }

    @RequestMapping(value = "/api/signup", method = RequestMethod.POST)
    public void signup() {
        SIGNUPDto dto = new SIGNUPDto();
        signupService.MAIN(dto);
    }
}
