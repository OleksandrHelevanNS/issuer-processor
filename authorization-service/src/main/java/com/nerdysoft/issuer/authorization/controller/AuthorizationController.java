package com.nerdysoft.issuer.authorization.controller;

import com.nerdysoft.issuer.authorization.dto.AuthorizationRequestDto;
import com.nerdysoft.issuer.authorization.dto.AuthorizationResponseDto;
import com.nerdysoft.issuer.authorization.dto.ReversalRequestDto;
import com.nerdysoft.issuer.authorization.mapper.AuthorizationMapper;
import com.nerdysoft.issuer.authorization.service.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1")
@RequiredArgsConstructor
public class AuthorizationController {

    private final AuthorizationService authorizations;
    private final AuthorizationMapper mapper;

    @PostMapping("/authorizations")
    AuthorizationResponseDto authorize(@RequestBody AuthorizationRequestDto request) {
        return mapper.toResponse(authorizations.authorize(mapper.toModel(request)));
    }

    @PostMapping("/reversals")
    AuthorizationResponseDto reverse(@RequestBody ReversalRequestDto request) {
        return mapper.toResponse(authorizations.reverse(mapper.toKey(request)));
    }
}
