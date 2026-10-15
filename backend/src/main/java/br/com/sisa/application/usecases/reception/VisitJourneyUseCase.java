package br.com.sisa.application.usecases.reception;

import java.util.List;
import java.util.UUID;

public interface VisitJourneyUseCase {

    /** Every step of the visit so far, oldest first. */
    List<JourneyStep> journey(UUID visitId);
}
