package br.com.sisa.adapters.inbound.dto.v1;

import java.util.UUID;

public record PatientResponse(UUID id, String cpf, String patientName, Integer age, String sex) {
}
