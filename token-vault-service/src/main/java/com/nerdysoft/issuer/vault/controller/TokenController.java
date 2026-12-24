package com.nerdysoft.issuer.vault.controller;

import com.nerdysoft.issuer.vault.dto.TokenResponse;
import com.nerdysoft.issuer.vault.dto.TokenizeRequest;
import com.nerdysoft.issuer.vault.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1")
@RequiredArgsConstructor
public class TokenController {

    private final TokenService tokens;

    @PostMapping("/tokens")
    ResponseEntity<TokenResponse> tokenize(@RequestBody TokenizeRequest request) {
        return ResponseEntity.of(tokens.tokenize(request.pan()));
    }
}
