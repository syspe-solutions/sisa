package br.com.sisa.adapters.inbound.mappers.v1;

import br.com.sisa.adapters.inbound.dto.v1.CalledResponse;
import br.com.sisa.adapters.inbound.dto.v1.CreateReceptionRequest;
import br.com.sisa.adapters.inbound.dto.v1.ServiceTypeResponse;
import br.com.sisa.adapters.inbound.dto.v1.TicketResponse;
import br.com.sisa.adapters.inbound.dto.v1.VisitResponse;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.application.usecases.reception.TicketDetails;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;
import br.com.sisa.domain.reception.ServiceType;

public final class ReceptionWebMapper {

    private ReceptionWebMapper() {
    }

    public static CheckInVisitCommand toCommand(CreateReceptionRequest request) {
        return new CheckInVisitCommand(
                request.code(),
                request.cpf(),
                request.patientName(),
                request.age(),
                request.sex(),
                request.serviceTypeCode());
    }

    public static VisitResponse toResponse(VisitDetails details) {
        return new VisitResponse(
                details.visit().getId(),
                details.visit().getPatientId(),
                details.visit().getServiceTypeId(),
                details.visit().getCallCode(),
                details.visit().getArrivedAt(),
                details.patientName(),
                details.age(),
                details.sex());
    }

    public static TicketResponse toResponse(TicketDetails ticket) {
        return new TicketResponse(
                ticket.visit().getCallCode(),
                ticket.serviceType().code(),
                ticket.serviceType().name(),
                ticket.visit().getArrivedAt());
    }

    public static ServiceTypeResponse toResponse(ServiceType serviceType) {
        return new ServiceTypeResponse(serviceType.id(), serviceType.code(), serviceType.name());
    }

    public static CalledResponse toResponse(CalledPanelList called) {
        return new CalledResponse(called.code(), called.room(), called.patientName());
    }
}
