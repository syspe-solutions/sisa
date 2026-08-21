package br.com.sisa.application.usecases.reception;

import java.util.UUID;

public interface FindVisitUseCase {
    VisitDetails findById(UUID id);

    VisitDetails findByCallCode(String callCode);
}
