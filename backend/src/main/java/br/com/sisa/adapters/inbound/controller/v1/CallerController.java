package br.com.sisa.adapters.inbound.controller.v1;

import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import br.com.sisa.adapters.inbound.dto.v1.CalledResponse;
import br.com.sisa.adapters.inbound.mappers.v1.ReceptionWebMapper;
import br.com.sisa.application.usecases.caller.CallUseCase;
import br.com.sisa.application.usecases.reception.CalledPanelUseCase;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/calleds")
@RequiredArgsConstructor
public class CallerController {

    private final CalledPanelUseCase calledPanelUseCase;
    private final CallUseCase callUseCase;
    private final CalledPanelSseBroadcaster calledPanelBroadcaster;

    @PostMapping("/{serviceTypeCode}/current")
    public CalledResponse callCurrent(@PathVariable String serviceTypeCode) {
        return ReceptionWebMapper.toResponse(callUseCase.callCurrent(serviceTypeCode));
    }

    @PostMapping("/{serviceTypeCode}/next")
    public CalledResponse callNext(@PathVariable String serviceTypeCode,
            @RequestParam(required = false) UUID environmentId) {
        return ReceptionWebMapper.toResponse(callUseCase.callNext(serviceTypeCode, environmentId));
    }

    @PostMapping("/{serviceTypeCode}/previous")
    public CalledResponse callPrevious(@PathVariable String serviceTypeCode) {
        return ReceptionWebMapper.toResponse(callUseCase.callPrevious(serviceTypeCode));
    }

    @GetMapping(value = "/panel", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamPanel() {
        List<CalledResponse> snapshot = calledPanelUseCase.panel().stream()
                .map(ReceptionWebMapper::toResponse)
                .toList();
        return calledPanelBroadcaster.subscribe(snapshot);
    }
}
