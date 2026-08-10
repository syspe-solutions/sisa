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
    private final TriageColor riskColor;
    private final String flowchart;
    private final String practitionerName;
    private final String practitionerLicenseNumber;
    private final LocalDateTime classifiedAt;

    @Builder(access = AccessLevel.PRIVATE)
    private Triage(UUID id, String patientName, String visitNumber, Integer age, String sex,
            LocalDateTime arrivedAt, String chiefComplaint, TriageColor riskColor, String flowchart,
            String practitionerName, String practitionerLicenseNumber, LocalDateTime classifiedAt) {
        this.id = id;
        this.patientName = patientName;
        this.visitNumber = visitNumber;
        this.age = age;
        this.sex = sex;
        this.arrivedAt = arrivedAt;
        this.chiefComplaint = chiefComplaint;
        this.riskColor = riskColor;
        this.flowchart = flowchart;
        this.practitionerName = practitionerName;
        this.practitionerLicenseNumber = practitionerLicenseNumber;
        this.classifiedAt = classifiedAt;
    }

    public static Triage classify(String patientName, String visitNumber, Integer age, String sex,
            LocalDateTime arrivedAt, String chiefComplaint, TriageColor riskColor, String flowchart,
            String practitionerName, String practitionerLicenseNumber) {
        return Triage.builder()
                .id(UUID.randomUUID())
                .patientName(patientName)
                .visitNumber(visitNumber)
                .age(age)
                .sex(sex)
                .arrivedAt(arrivedAt)
                .chiefComplaint(chiefComplaint)
                .riskColor(riskColor)
                .flowchart(flowchart)
                .practitionerName(practitionerName)
                .practitionerLicenseNumber(practitionerLicenseNumber)
                .classifiedAt(LocalDateTime.now())
                .build();
    }

    public static Triage restore(UUID id, String patientName, String visitNumber, Integer age, String sex,
            LocalDateTime arrivedAt, String chiefComplaint, TriageColor riskColor, String flowchart,
            String practitionerName, String practitionerLicenseNumber, LocalDateTime classifiedAt) {
        return Triage.builder()
                .id(id)
                .patientName(patientName)
                .visitNumber(visitNumber)
                .age(age)
                .sex(sex)
                .arrivedAt(arrivedAt)
                .chiefComplaint(chiefComplaint)
                .riskColor(riskColor)
                .flowchart(flowchart)
                .practitionerName(practitionerName)
                .practitionerLicenseNumber(practitionerLicenseNumber)
                .classifiedAt(classifiedAt)
                .build();
    }
}
