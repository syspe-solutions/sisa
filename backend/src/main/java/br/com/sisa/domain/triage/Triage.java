package br.com.sisa.domain.triage;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Triage {

    private final UUID id;
    private final UUID visitId;
    private final String chiefComplaint;
    private final TriageColor riskColor;
    private final String flowchart;
    private final String practitionerName;
    private final String practitionerLicenseNumber;
    private final LocalDateTime classifiedAt;

    @Builder(access = AccessLevel.PRIVATE)
    private Triage(UUID id, UUID visitId, String chiefComplaint, TriageColor riskColor, String flowchart,
            String practitionerName, String practitionerLicenseNumber, LocalDateTime classifiedAt) {
        this.id = id;
        this.visitId = visitId;
        this.chiefComplaint = chiefComplaint;
        this.riskColor = riskColor;
        this.flowchart = flowchart;
        this.practitionerName = practitionerName;
        this.practitionerLicenseNumber = practitionerLicenseNumber;
        this.classifiedAt = classifiedAt;
    }

    public static Triage classify(UUID visitId, String chiefComplaint, TriageColor riskColor, String flowchart,
            String practitionerName, String practitionerLicenseNumber) {
        return Triage.builder()
                .id(UUID.randomUUID())
                .visitId(visitId)
                .chiefComplaint(chiefComplaint)
                .riskColor(riskColor)
                .flowchart(flowchart)
                .practitionerName(practitionerName)
                .practitionerLicenseNumber(practitionerLicenseNumber)
                .classifiedAt(LocalDateTime.now())
                .build();
    }

    public static Triage restore(UUID id, UUID visitId, String chiefComplaint, TriageColor riskColor,
            String flowchart, String practitionerName, String practitionerLicenseNumber,
            LocalDateTime classifiedAt) {
        return Triage.builder()
                .id(id)
                .visitId(visitId)
                .chiefComplaint(chiefComplaint)
                .riskColor(riskColor)
                .flowchart(flowchart)
                .practitionerName(practitionerName)
                .practitionerLicenseNumber(practitionerLicenseNumber)
                .classifiedAt(classifiedAt)
                .build();
    }
}
