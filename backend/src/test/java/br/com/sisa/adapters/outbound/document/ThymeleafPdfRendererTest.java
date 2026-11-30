package br.com.sisa.adapters.outbound.document;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.document.AttendanceDeclaration;
import br.com.sisa.domain.document.Medication;
import br.com.sisa.domain.document.MedicalCertificate;
import br.com.sisa.domain.document.Prescription;
import br.com.sisa.domain.patient.Patient;

class ThymeleafPdfRendererTest {

    private final ThymeleafPdfRenderer pdfRenderer = new ThymeleafPdfRenderer();
    private final Clinic clinic = new Clinic(UUID.randomUUID(), "Clínica Central", "12.345.678/0001-90", "1234567");
    private final Patient patient = Patient.register("12345678901", "Maria Silva", 34, "F");

    @Test
    void shouldRenderAPrescriptionPdf() {
        Prescription prescription = Prescription.issue(patient.getId(), null, UUID.randomUUID(), "Dr. João",
                "123456", List.of(new Medication("Dipirona", "500mg", "8/8h")), "Repouso");

        byte[] pdf = pdfRenderer.render("prescription",
                Map.of("clinic", clinic, "patient", patient, "prescription", prescription));

        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void shouldRenderAMedicalCertificatePdf() {
        MedicalCertificate medicalCertificate = MedicalCertificate.issue(patient.getId(), null, UUID.randomUUID(),
                "Dr. João", "123456", "Gripe", "J11", 3, LocalDate.of(2026, 11, 9));

        byte[] pdf = pdfRenderer.render("medical-certificate",
                Map.of("clinic", clinic, "patient", patient, "medicalCertificate", medicalCertificate));

        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void shouldRenderAnAttendanceDeclarationPdf() {
        AttendanceDeclaration attendanceDeclaration = AttendanceDeclaration.issue(patient.getId(), null,
                UUID.randomUUID(), "Dr. João", "123456", LocalDate.of(2026, 11, 9), LocalTime.of(8, 0),
                LocalTime.of(9, 0), "Consulta de rotina");

        byte[] pdf = pdfRenderer.render("attendance-declaration",
                Map.of("clinic", clinic, "patient", patient, "attendanceDeclaration", attendanceDeclaration));

        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }
}
