package br.com.sisa.application.usecases.reception;

import java.util.UUID;

import br.com.sisa.domain.reception.Visit;

public interface FindVisitUseCase {

    Visit findById(UUID id);
}
