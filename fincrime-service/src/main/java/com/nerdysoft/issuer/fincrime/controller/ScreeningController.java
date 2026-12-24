package com.nerdysoft.issuer.fincrime.controller;

import com.nerdysoft.issuer.fincrime.dto.ScreeningRequest;
import com.nerdysoft.issuer.fincrime.dto.ScreeningResponse;
import com.nerdysoft.issuer.fincrime.service.ScreeningService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1")
@RequiredArgsConstructor
public class ScreeningController {

    private final ScreeningService screening;

    @PostMapping("/screenings")
    ScreeningResponse screen(@RequestBody ScreeningRequest request) {
        return screening.screen(request);
    }
}
