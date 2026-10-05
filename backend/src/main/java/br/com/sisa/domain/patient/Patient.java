package br.com.sisa.domain.patient;

import java.util.UUID;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Patient {

    private final UUID id;
    private final String cpf;
    private final String patientName;
    private final Integer age;
    private final String sex;

    @Builder(access = AccessLevel.PRIVATE)
    private Patient(UUID id, String cpf, String patientName, Integer age, String sex) {
        this.id = id;
        this.cpf = cpf;
        this.patientName = patientName;
        this.age = age;
        this.sex = sex;
    }

    public static Patient register(String cpf, String patientName, Integer age, String sex) {
        return Patient.builder()
                .id(UUID.randomUUID())
                .cpf(cpf)
                .patientName(patientName)
                .age(age)
                .sex(sex)
                .build();
    }

    public Patient update(String cpf, String patientName, Integer age, String sex) {
        return Patient.builder()
                .id(id)
                .cpf(cpf)
                .patientName(patientName)
                .age(age)
                .sex(sex)
                .build();
    }

    public static Patient restore(UUID id, String cpf, String patientName, Integer age, String sex) {
        return Patient.builder()
                .id(id)
                .cpf(cpf)
                .patientName(patientName)
                .age(age)
                .sex(sex)
                .build();
    }
}
