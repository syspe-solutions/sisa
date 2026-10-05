package br.com.sisa.adapters.inbound.controller.v1;

import br.com.sisa.adapters.inbound.dto.v1.CreateAccountRequest;
import br.com.sisa.adapters.inbound.dto.v1.CreateAccountResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/accounts/")
@RequiredArgsConstructor
public class AccountController {
    // TODO: wire CreateAccountUseCase once it's implemented — stubbed just
    // to keep the module compiling.
    @PostMapping
    public ResponseEntity<CreateAccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
