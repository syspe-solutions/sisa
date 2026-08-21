package br.com.sisa.adapters.inbound.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.MeResponse;
import br.com.sisa.domain.account.AuthenticatedUser;

@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    @GetMapping
    public MeResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return new MeResponse(user.getId(), user.getEmail(), user.getName(), user.getRoles());
    }
}
