package br.com.sisa.adapters.inbound.dto;

import java.util.UUID;

public record ServiceTypeResponse(UUID id, String code, String name) {
}
