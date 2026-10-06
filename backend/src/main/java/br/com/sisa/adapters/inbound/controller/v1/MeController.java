package br.com.sisa.adapters.inbound.controller.v1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.MeResponse;
import br.com.sisa.adapters.inbound.mappers.v1.UserWebMapper;
import br.com.sisa.domain.account.AuthenticatedUser;

@RestController
@RequestMapping(ApiV1.PREFIX + "/me")
public class MeController {

    @GetMapping
    public MeResponse me(@CurrentUser AuthenticatedUser user) {
        return UserWebMapper.toMeResponse(user);
    }
}
