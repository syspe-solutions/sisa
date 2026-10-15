package br.com.sisa.application.ports.out;

import java.util.List;
import java.util.UUID;

import br.com.sisa.domain.reception.VisitMovement;

public interface VisitMovementRepository {

    VisitMovement save(VisitMovement movement);

    /** Oldest first. */
    List<VisitMovement> findByVisitId(UUID visitId);
}
