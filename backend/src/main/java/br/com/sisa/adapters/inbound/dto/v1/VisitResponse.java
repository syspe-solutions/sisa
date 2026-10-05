package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDateTime;
import java.util.UUID;

public record VisitResponse(
        UUID id,
        UUID patientId,
        UUID serviceTypeId,
        String callCode,
        LocalDateTime arrivedAt,
        String patientName,
        Integer age,
        String sex) {
}
