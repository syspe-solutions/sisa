package br.com.sisa.adapters.inbound.dto.v1;

import java.util.List;
import java.util.UUID;

public record RoleResponse(UUID id, String name, List<String> authorities) {
}
