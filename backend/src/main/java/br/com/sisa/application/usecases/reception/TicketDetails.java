package br.com.sisa.application.usecases.reception;

import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.Visit;

/** A ticket issued at the totem: the visit plus the service type it was taken for. */
public record TicketDetails(Visit visit, ServiceType serviceType) {
}
