package br.com.sisa.application.usecases.reception.commands;

public record CheckInVisitCommand(
        String code,
        String cpf,
        String patientName,
        Integer age,
        String sex,
        String serviceTypeCode) {
}
