package br.com.sisa.domain.reception;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Visit {

    private final UUID id;
    private final UUID patientId;
    private final UUID serviceTypeId;
    private final String callCode;
    private final LocalDateTime arrivedAt;
    private final VisitStatus status;
    private final LocalDateTime calledAt;

    @Builder(access = AccessLevel.PRIVATE)
    private Visit(UUID id, UUID patientId, UUID serviceTypeId, String callCode, LocalDateTime arrivedAt,
            VisitStatus status, LocalDateTime calledAt) {
        this.id = id;
        this.patientId = patientId;
        this.serviceTypeId = serviceTypeId;
        this.callCode = callCode;
        this.arrivedAt = arrivedAt;
        this.status = status;
        this.calledAt = calledAt;
    }

    public static Visit checkIn(UUID patientId, UUID serviceTypeId, String callCode, LocalDateTime arrivedAt) {
        return Visit.builder()
                .id(UUID.randomUUID())
                .patientId(patientId)
                .serviceTypeId(serviceTypeId)
                .callCode(callCode)
                .arrivedAt(arrivedAt)
                .status(VisitStatus.WAITING)
                .build();
    }

    public static Visit restore(UUID id, UUID patientId, UUID serviceTypeId, String callCode,
            LocalDateTime arrivedAt, VisitStatus status, LocalDateTime calledAt) {
        return Visit.builder()
                .id(id)
                .patientId(patientId)
                .serviceTypeId(serviceTypeId)
                .callCode(callCode)
                .arrivedAt(arrivedAt)
                .status(status)
                .calledAt(calledAt)
                .build();
    }

    public Visit call(LocalDateTime calledAt) {
        return Visit.builder()
                .id(id)
                .patientId(patientId)
                .serviceTypeId(serviceTypeId)
                .callCode(callCode)
                .arrivedAt(arrivedAt)
                .status(VisitStatus.CALLED)
                .calledAt(calledAt)
                .build();
    }
}
