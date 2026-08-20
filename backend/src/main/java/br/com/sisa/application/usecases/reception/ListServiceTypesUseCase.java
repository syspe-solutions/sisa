package br.com.sisa.application.usecases.reception;

import java.util.List;

import br.com.sisa.domain.reception.ServiceType;

public interface ListServiceTypesUseCase {

    List<ServiceType> list();
}
