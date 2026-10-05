package br.com.sisa.adapters.inbound.dto.v1;

import java.util.List;
import java.util.UUID;

public record MeResponse(UUID id, String email, String name, String licenseNumber, List<String> roles) {
}
