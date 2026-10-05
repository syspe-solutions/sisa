package br.com.sisa.adapters.inbound.dto.v1;

import java.util.UUID;

public record CreateAccountResponse(
    UUID id,
    String cpf,
    String name
){
}
