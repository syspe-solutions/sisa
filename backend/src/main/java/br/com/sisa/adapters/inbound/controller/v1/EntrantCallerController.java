package br.com.sisa.adapters.inbound.controller.v1;

import java.util.UUID;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.CalledResponse;
import br.com.sisa.adapters.inbound.mappers.v1.ReceptionWebMapper;
import br.com.sisa.application.usecases.caller.CallEntrantUseCase;
import lombok.RequiredArgsConstructor;

/** The counter's calls: bringing up totem tickets not registered yet, by their code alone. */
@RestController
@RequestMapping(ApiV1.PREFIX + "/calleds/entrants")
@RequiredArgsConstructor
public class EntrantCallerController {

    private final CallEntrantUseCase callEntrantUseCase;

    @PostMapping("/{serviceTypeCode}/current")
    public CalledResponse callCurrent(@PathVariable String serviceTypeCode) {
        return ReceptionWebMapper.toResponse(callEntrantUseCase.callCurrentEntrant(serviceTypeCode));
    }

    @PostMapping("/{serviceTypeCode}/next")
    public CalledResponse callNext(@PathVariable String serviceTypeCode,
            @RequestParam(required = false) UUID environmentId) {
        return ReceptionWebMapper.toResponse(callEntrantUseCase.callNextEntrant(serviceTypeCode, environmentId));
    }

    @PostMapping("/{serviceTypeCode}/previous")
    public CalledResponse callPrevious(@PathVariable String serviceTypeCode) {
        return ReceptionWebMapper.toResponse(callEntrantUseCase.callPreviousEntrant(serviceTypeCode));
    }
}
