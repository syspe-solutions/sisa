package br.com.sisa.triage.domain.port.in;

import java.util.List;

import br.com.sisa.triage.domain.model.Triage;

public interface ListTriagesUseCase {

    List<Triage> list();
}
