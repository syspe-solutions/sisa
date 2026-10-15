package br.com.sisa.adapters.inbound.dto.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateClinicRequest(@NotBlank @Size(max = 255) String name, String cnpj, String cnes) {
}
