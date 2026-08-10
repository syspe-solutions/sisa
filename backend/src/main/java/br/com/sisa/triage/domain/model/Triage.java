package br.com.sisa.triage.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Triage {

    private final UUID id;
    private final String patientName;
    private final String visitNumber;
    private final Integer age;
    private final String sex;
    private final LocalDateTime arrivedAt;
    private final String chiefComplaint;
    private final TriageColor triageColor;
    private final String flowchart;
    private final String professionalName;
    private final String professionalLicenseNumber;
    private final LocalDateTime classifiedAt;

    @Builder(access = AccessLevel.PRIVATE)
    private Triage(UUID id, String patientName, String visitNumber, Integer age, String sex,
            LocalDateTime arrivedAt, String chiefComplaint, TriageColor triageColor, String flowchart,
            String professionalName, String professionalLicenseNumber, LocalDateTime classifiedAt) {
        this.id = id;
        this.patientName = patientName;
        this.visitNumber = visitNumber;
        this.age = age;
        this.sex = sex;
        this.arrivedAt = arrivedAt;
        this.chiefComplaint = chiefComplaint;
        this.triageColor = triageColor;
        this.flowchart = flowchart;
        this.professionalName = professionalName;
        this.professionalLicenseNumber = professionalLicenseNumber;
        this.classifiedAt = classifiedAt;
    }

    public static Triage classify(String patientName, String visitNumber, Integer age, String sex,
            LocalDateTime arrivedAt, String chiefComplaint, TriageColor triageColor, String flowchart,
            String professionalName, String professionalLicenseNumber) {
        return Triage.builder()
                .id(UUID.randomUUID())
                .patientName(patientName)
                .visitNumber(visitNumber)
                .age(age)
                .sex(sex)
                .arrivedAt(arrivedAt)
                .chiefComplaint(chiefComplaint)
                .triageColor(triageColor)
                .flowchart(flowchart)
                .professionalName(professionalName)
                .professionalLicenseNumber(professionalLicenseNumber)
                .classifiedAt(LocalDateTime.now())
                .build();
    }

    public static Triage restore(UUID id, String patientName, String visitNumber, Integer age,
            String sex, LocalDateTime arrivedAt, String chiefComplaint, TriageColor triageColor, String flowchart,
            String professionalName, String professionalLicenseNumber, LocalDateTime classifiedAt) {
        return Triage.builder()
                .id(id)
                .patientName(patientName)
                .visitNumber(visitNumber)
                .age(age)
                .sex(sex)
                .arrivedAt(arrivedAt)
                .chiefComplaint(chiefComplaint)
                .triageColor(triageColor)
                .flowchart(flowchart)
                .professionalName(professionalName)
                .professionalLicenseNumber(professionalLicenseNumber)
                .classifiedAt(classifiedAt)
                .build();
    }
}
