package br.com.sisa.adapters.inbound.controller.v1;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import br.com.sisa.adapters.inbound.dto.v1.CalledResponse;
import br.com.sisa.adapters.inbound.mappers.v1.ReceptionWebMapper;
import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.application.usecases.reception.CalledPanelList;

/**
 * Keeps the open SSE connections of the call panel and fans out every new
 * call to them. Implements the {@link CalledPanelPublisher} output port so the
 * application layer never sees {@link SseEmitter}. It is a separate bean from
 * the controller, otherwise the service that publishes and the controller that
 * reads from that service would depend on each other.
 */
@Component
class CalledPanelSseBroadcaster implements CalledPanelPublisher {

    private static final String SNAPSHOT_EVENT_NAME = "snapshot";
    private static final String CALLED_EVENT_NAME = "called";
    private static final long PANEL_EMITTER_TIMEOUT_MILLISECONDS = Long.MAX_VALUE;

    private final List<SseEmitter> panelEmitters = new CopyOnWriteArrayList<>();

    SseEmitter subscribe(List<CalledResponse> snapshot) {
        SseEmitter panelEmitter = new SseEmitter(PANEL_EMITTER_TIMEOUT_MILLISECONDS);
        panelEmitters.add(panelEmitter);

        panelEmitter.onCompletion(() -> panelEmitters.remove(panelEmitter));
        panelEmitter.onTimeout(() -> panelEmitters.remove(panelEmitter));
        panelEmitter.onError(error -> panelEmitters.remove(panelEmitter));

        sendEvent(panelEmitter, SNAPSHOT_EVENT_NAME, snapshot);

        return panelEmitter;
    }

    @Override
    public void publish(CalledPanelList called) {
        CalledResponse calledResponse = ReceptionWebMapper.toResponse(called);
        for (SseEmitter panelEmitter : panelEmitters) {
            sendEvent(panelEmitter, CALLED_EVENT_NAME, calledResponse);
        }
    }

    private void sendEvent(SseEmitter panelEmitter, String eventName, Object payload) {
        try {
            panelEmitter.send(SseEmitter.event().name(eventName).data(payload, MediaType.APPLICATION_JSON));
        } catch (IOException | IllegalStateException sendFailure) {
            panelEmitter.completeWithError(sendFailure);
            panelEmitters.remove(panelEmitter);
        }
    }
}
