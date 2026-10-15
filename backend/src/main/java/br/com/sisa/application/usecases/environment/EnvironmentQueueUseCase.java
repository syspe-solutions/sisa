package br.com.sisa.application.usecases.environment;

import java.util.List;
import java.util.UUID;

public interface EnvironmentQueueUseCase {

    /** Who is waiting for this environment, in the order they would be called: most urgent first,
     * then by arrival. */
    List<QueuedVisit> queue(UUID environmentId);
}
