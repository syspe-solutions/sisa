package br.com.sisa.application.usecases.patient.commands;

public record PatientCommand(String cpf, String patientName, Integer age, String sex) {
}
