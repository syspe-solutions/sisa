package br.com.sisa.domain.reception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.domain.environment.EnvironmentType;

class VisitTest {

    private final LocalDateTime arrivedAt = LocalDateTime.now().minusMinutes(30);

    private Visit waiting() {
        return Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "001", arrivedAt);
    }

    @Test
    void shouldWalkTheWholeJourney() {
        Visit called = waiting().call(LocalDateTime.now(), UUID.randomUUID());
        Visit attending = called.startAttendance();
        Visit finished = attending.finish(LocalDateTime.now());

        assertThat(called.getStatus()).isEqualTo(VisitStatus.CALLED);
        assertThat(attending.getStatus()).isEqualTo(VisitStatus.IN_ATTENDANCE);
        assertThat(finished.getStatus()).isEqualTo(VisitStatus.FINISHED);
        assertThat(finished.getFinishedAt()).isNotNull();
    }

    @Test
    void shouldReturnToTheQueueWhenForwardedKeepingTheArrivalTime() {
        Visit attending = waiting().call(LocalDateTime.now(), UUID.randomUUID()).startAttendance();

        Visit forwarded = attending.forwardTo(EnvironmentType.COLLECTION_ROOM);

        assertThat(forwarded.getStatus()).isEqualTo(VisitStatus.WAITING);
        assertThat(forwarded.getDestinationType()).isEqualTo(EnvironmentType.COLLECTION_ROOM);
        assertThat(forwarded.getCalledAt()).isNull();
        assertThat(forwarded.getCalledEnvironmentId()).isNull();
        assertThat(forwarded.getArrivedAt()).isEqualTo(arrivedAt);
        assertThat(forwarded.getId()).isEqualTo(attending.getId());
    }

    @Test
    void shouldOnlyStartAttendanceAfterBeingCalled() {
        assertThrows(InvalidVisitTransitionException.class, () -> waiting().startAttendance());
    }

    @Test
    void shouldNotFinishAVisitThatWasNeverCalled() {
        assertThrows(InvalidVisitTransitionException.class, () -> waiting().finish(LocalDateTime.now()));
    }

    @Test
    void shouldNotMoveAFinishedVisit() {
        Visit finished = waiting().call(LocalDateTime.now(), null).finish(LocalDateTime.now());

        assertThrows(InvalidVisitTransitionException.class, () -> finished.forwardTo(EnvironmentType.TRIAGE));
        assertThrows(InvalidVisitTransitionException.class, () -> finished.finish(LocalDateTime.now()));
    }

    @Test
    void shouldNotForwardATicketNobodyRegisteredYet() {
        Visit ticket = Visit.issueTicket(UUID.randomUUID(), "002", arrivedAt);

        assertThrows(InvalidVisitTransitionException.class, () -> ticket.forwardTo(EnvironmentType.TRIAGE));
    }

    @Test
    void shouldBeQueuedForAnyEnvironmentUntilRouted() {
        Visit routed = waiting().forwardTo(EnvironmentType.CONSULTATION_ROOM);

        assertThat(waiting().isQueuedFor(EnvironmentType.COLLECTION_ROOM)).isTrue();
        assertThat(routed.isQueuedFor(EnvironmentType.CONSULTATION_ROOM)).isTrue();
        assertThat(routed.isQueuedFor(EnvironmentType.COLLECTION_ROOM)).isFalse();
    }
}
