package br.com.sisa.adapters.inbound.mappers;

import br.com.sisa.adapters.inbound.dto.CreateReceptionRequest;
import br.com.sisa.adapters.inbound.dto.ServiceTypeResponse;
import br.com.sisa.adapters.inbound.dto.VisitResponse;
import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.Visit;

public final class ReceptionWebMapper {

    private ReceptionWebMapper() {
    }

    public static CheckInVisitCommand toCommand(CreateReceptionRequest request) {
        return new CheckInVisitCommand(
                request.cpf(),
                request.patientName(),
                request.age(),
                request.sex(),
                request.serviceTypeCode());
    }

    public static VisitResponse toResponse(Visit visit) {
        return new VisitResponse(
                visit.getId(),
                visit.getPatientId(),
                visit.getServiceTypeId(),
                visit.getCallCode(),
                visit.getArrivedAt());
    }

    public static ServiceTypeResponse toResponse(ServiceType serviceType) {
        return new ServiceTypeResponse(serviceType.id(), serviceType.code(), serviceType.name());
    }
}
