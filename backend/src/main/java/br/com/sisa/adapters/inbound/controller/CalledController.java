package br.com.sisa.adapters.inbound.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.CalledResponse;
import br.com.sisa.adapters.inbound.mappers.ReceptionWebMapper;
import br.com.sisa.application.usecases.reception.CalledPanelUseCase;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/calleds")
@RequiredArgsConstructor
public class CalledController {

    private final CalledPanelUseCase calledPanelUseCase;

    @GetMapping("/panel")
    public List<CalledResponse> panel() {
        return calledPanelUseCase.panel().stream()
                .map(ReceptionWebMapper::toResponse)
                .toList();
    }
}
