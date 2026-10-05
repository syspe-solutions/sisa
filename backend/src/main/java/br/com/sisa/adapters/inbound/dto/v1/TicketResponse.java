package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDateTime;

public record TicketResponse(String code, String serviceTypeCode, String serviceTypeName, LocalDateTime issuedAt) {
}
