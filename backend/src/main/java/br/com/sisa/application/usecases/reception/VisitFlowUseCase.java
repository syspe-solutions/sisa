package br.com.sisa.application.usecases.reception;

import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;

/** Moving a visit through the clinic once it has been called. */
public interface VisitFlowUseCase {

    /** The person showed up at the environment they were called to. */
    VisitDetails startAttendance(UUID visitId);

    /** Sends the person to the queue of another kind of environment. */
    VisitDetails forward(UUID visitId, EnvironmentType destination);

    VisitDetails finish(UUID visitId);
}
