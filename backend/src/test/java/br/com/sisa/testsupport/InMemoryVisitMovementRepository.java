package br.com.sisa.testsupport;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.domain.reception.VisitMovement;

public class InMemoryVisitMovementRepository implements VisitMovementRepository {

    private final List<VisitMovement> movements = new ArrayList<>();

    @Override
    public VisitMovement save(VisitMovement movement) {
        movements.add(movement);
        return movement;
    }

    @Override
    public List<VisitMovement> findByVisitId(UUID visitId) {
        return movements.stream().filter(movement -> movement.visitId().equals(visitId)).toList();
    }
}
