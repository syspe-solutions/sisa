package br.com.sisa.domain.reception;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

/**
 * One passage of a person through the clinic. After check-in it moves between queues:
 * {@code WAITING -> CALLED -> IN_ATTENDANCE}, then either {@code forwardTo} another kind of
 * environment (back to {@code WAITING} for that queue) or {@code FINISHED}.
 */
@Getter
public class Visit {

    private final UUID id;
    private final UUID patientId;
    private final UUID serviceTypeId;
    private final String callCode;
    private final LocalDateTime arrivedAt;
    private final VisitStatus status;
    private final LocalDateTime calledAt;
    private final UUID calledEnvironmentId;
    /** The kind of environment this visit is queued for; null while it is not routed anywhere,
     * in which case any environment may call it. */
    private final EnvironmentType destinationType;
    private final LocalDateTime finishedAt;

    @Builder(access = AccessLevel.PRIVATE, toBuilder = true)
    private Visit(UUID id, UUID patientId, UUID serviceTypeId, String callCode, LocalDateTime arrivedAt,
            VisitStatus status, LocalDateTime calledAt, UUID calledEnvironmentId, EnvironmentType destinationType,
            LocalDateTime finishedAt) {
        this.id = id;
        this.patientId = patientId;
        this.serviceTypeId = serviceTypeId;
        this.callCode = callCode;
        this.arrivedAt = arrivedAt;
        this.status = status;
        this.calledAt = calledAt;
        this.calledEnvironmentId = calledEnvironmentId;
        this.destinationType = destinationType;
        this.finishedAt = finishedAt;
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

    public static Visit issueTicket(UUID serviceTypeId, String callCode, LocalDateTime arrivedAt) {
        return Visit.builder()
                .id(UUID.randomUUID())
                .serviceTypeId(serviceTypeId)
                .callCode(callCode)
                .arrivedAt(arrivedAt)
                .status(VisitStatus.ISSUED)
                .build();
    }

    public static Visit restore(UUID id, UUID patientId, UUID serviceTypeId, String callCode,
            LocalDateTime arrivedAt, VisitStatus status, LocalDateTime calledAt, UUID calledEnvironmentId,
            EnvironmentType destinationType, LocalDateTime finishedAt) {
        return new Visit(id, patientId, serviceTypeId, callCode, arrivedAt, status, calledAt, calledEnvironmentId,
                destinationType, finishedAt);
    }

    /** Completes a ticket issued at the totem: the patient is now known and the visit joins the queue.
     * The service type is the receptionist's call (the patient may have pressed the wrong button) and
     * the original arrival time is kept, so waiting time counts from the totem. */
    public Visit register(UUID patientId, UUID serviceTypeId) {
        return toBuilder()
                .patientId(patientId)
                .serviceTypeId(serviceTypeId)
                .status(VisitStatus.WAITING)
                .calledAt(null)
                .calledEnvironmentId(null)
                .build();
    }

    /** The environment is where the person is called to; null when the caller did not pick one. */
    public Visit call(LocalDateTime calledAt, UUID environmentId) {
        return toBuilder()
                .status(VisitStatus.CALLED)
                .calledAt(calledAt)
                .calledEnvironmentId(environmentId)
                .build();
    }

    /** The person showed up at the environment they were called to. */
    public Visit startAttendance() {
        if (status != VisitStatus.CALLED) {
            throw new InvalidVisitTransitionException(callCode, status, "iniciar o atendimento");
        }
        return toBuilder().status(VisitStatus.IN_ATTENDANCE).build();
    }

    /** Sends the person to the queue of another kind of environment; the arrival time is kept, so
     * waiting time keeps counting from the first check-in. */
    public Visit forwardTo(EnvironmentType destination) {
        if (!canBeForwarded()) {
            throw new InvalidVisitTransitionException(callCode, status, "ser encaminhada");
        }
        return toBuilder()
                .status(VisitStatus.WAITING)
                .destinationType(destination)
                .calledAt(null)
                .calledEnvironmentId(null)
                .build();
    }

    public Visit finish(LocalDateTime finishedAt) {
        if (status != VisitStatus.CALLED && status != VisitStatus.IN_ATTENDANCE) {
            throw new InvalidVisitTransitionException(callCode, status, "ser finalizada");
        }
        return toBuilder().status(VisitStatus.FINISHED).finishedAt(finishedAt).build();
    }

    public boolean canBeForwarded() {
        return status == VisitStatus.WAITING || status == VisitStatus.CALLED || status == VisitStatus.IN_ATTENDANCE;
    }

    /** Whether an environment of this type may call the visit from its queue. */
    public boolean isQueuedFor(EnvironmentType environmentType) {
        return destinationType == null || destinationType == environmentType;
    }
}
