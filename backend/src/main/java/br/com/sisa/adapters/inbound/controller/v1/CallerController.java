package br.com.sisa.adapters.inbound.controller.v1;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import br.com.sisa.adapters.inbound.dto.v1.CalledResponse;
import br.com.sisa.adapters.inbound.mappers.v1.ReceptionWebMapper;
import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.application.usecases.caller.CallUseCase;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.application.usecases.reception.CalledPanelUseCase;
import lombok.RequiredArgsConstructor;

/**
 * Also implements the {@link CalledPanelPublisher} output port: the SSE
 * subscriptions and the broadcast to them are two sides of the same
 * connection pool, so keeping them in one class avoids leaking SseEmitter
 * into the application layer.
 */
@RestController
@RequestMapping("/api/v1/calleds")
@RequiredArgsConstructor
public class CallerController implements CalledPanelPublisher {

    private static final String SNAPSHOT_EVENT_NAME = "snapshot";
    private static final String CALLED_EVENT_NAME = "called";
    private static final long PANEL_EMITTER_TIMEOUT_MILLISECONDS = Long.MAX_VALUE;

    private final List<SseEmitter> panelEmitters = new CopyOnWriteArrayList<>();
    private final CalledPanelUseCase calledPanelUseCase;
    private final CallUseCase callUseCase;

    @PostMapping("/{serviceTypeCode}/current")
    public CalledResponse callCurrent(@PathVariable String serviceTypeCode) {
        return ReceptionWebMapper.toResponse(callUseCase.callCurrent(serviceTypeCode));
    }

    @PostMapping("/{serviceTypeCode}/next")
    public CalledResponse callNext(@PathVariable String serviceTypeCode) {
        return ReceptionWebMapper.toResponse(callUseCase.callNext(serviceTypeCode));
    }

    @PostMapping("/{serviceTypeCode}/previous")
    public CalledResponse callPrevious(@PathVariable String serviceTypeCode) {
        return ReceptionWebMapper.toResponse(callUseCase.callPrevious(serviceTypeCode));
    }

    @GetMapping(value = "/panel", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamPanel() {
        SseEmitter panelEmitter = new SseEmitter(PANEL_EMITTER_TIMEOUT_MILLISECONDS);
        panelEmitters.add(panelEmitter);

        panelEmitter.onCompletion(() -> panelEmitters.remove(panelEmitter));
        panelEmitter.onTimeout(() -> panelEmitters.remove(panelEmitter));
        panelEmitter.onError(error -> panelEmitters.remove(panelEmitter));

        sendSnapshot(panelEmitter);

        return panelEmitter;
    }

    @Override
    public void publish(CalledPanelList called) {
        CalledResponse calledResponse = ReceptionWebMapper.toResponse(called);
        for (SseEmitter panelEmitter : panelEmitters) {
            sendEvent(panelEmitter, CALLED_EVENT_NAME, calledResponse);
        }
    }

    private void sendSnapshot(SseEmitter panelEmitter) {
        List<CalledResponse> snapshot = calledPanelUseCase.panel().stream()
                .map(ReceptionWebMapper::toResponse)
                .toList();
        sendEvent(panelEmitter, SNAPSHOT_EVENT_NAME, snapshot);
    }

    private void sendEvent(SseEmitter panelEmitter, String eventName, Object data) {
        try {
            panelEmitter.send(SseEmitter.event().name(eventName).data(data, MediaType.APPLICATION_JSON));
        } catch (IOException | IllegalStateException sendFailure) {
            panelEmitter.completeWithError(sendFailure);
            panelEmitters.remove(panelEmitter);
        }
    }
}
