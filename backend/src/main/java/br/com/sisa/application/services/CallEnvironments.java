package br.com.sisa.application.services;

import java.util.UUID;

import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.environment.EnvironmentDoesNotAttendServiceTypeException;
import br.com.sisa.domain.environment.EnvironmentInactiveException;
import br.com.sisa.domain.environment.EnvironmentNotFoundException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.Visit;

/** Where a call is made from and how that location is shown on the panel. */
final class CallEnvironments {

    private CallEnvironments() {
    }

    /** The environment a call is made from, or null when the caller did not pick one. */
    static Environment requireCallable(EnvironmentRepository environmentRepository, UUID environmentId,
            ServiceType serviceType) {
        if (environmentId == null) {
            return null;
        }
        Environment environment = environmentRepository.findById(environmentId)
                .orElseThrow(() -> new EnvironmentNotFoundException(environmentId));
        if (!environment.active()) {
            throw new EnvironmentInactiveException(environment.name());
        }
        if (!environment.attends(serviceType.id())) {
            throw new EnvironmentDoesNotAttendServiceTypeException(environment.name(), serviceType.name());
        }
        return environment;
    }

    /** The environment the visit was called to, falling back to the service type for older calls. */
    static String roomOf(EnvironmentRepository environmentRepository, Visit visit, ServiceType serviceType) {
        if (visit.getCalledEnvironmentId() == null) {
            return serviceType.name();
        }
        return environmentRepository.findById(visit.getCalledEnvironmentId())
                .map(Environment::name)
                .orElse(serviceType.name());
    }
}
