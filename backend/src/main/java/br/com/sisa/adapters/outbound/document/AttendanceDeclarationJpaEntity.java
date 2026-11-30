package br.com.sisa.adapters.outbound.document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "attendance_declarations")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class AttendanceDeclarationJpaEntity {

    @Id
    private UUID id;

    private UUID patientId;
    private UUID visitId;
    private UUID issuedByUserId;
    private String issuedByName;
    private String issuedByLicenseNumber;
    private LocalDate attendanceDate;
    private LocalTime attendanceStartTime;
    private LocalTime attendanceEndTime;
    private String purpose;
    private LocalDateTime issuedAt;
}
