package br.com.sisa.adapters.inbound.dto;

import java.util.List;
import java.util.UUID;

public record MeResponse(UUID id, String email, String name, List<String> roles) {
}
