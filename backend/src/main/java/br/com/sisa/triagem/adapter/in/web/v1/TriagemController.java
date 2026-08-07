package br.com.sisa.triagem.adapter.in.web.v1;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.triagem.adapter.in.web.v1.dto.CriarTriagemRequest;
import br.com.sisa.triagem.adapter.in.web.v1.dto.TriagemResponse;
import br.com.sisa.triagem.domain.model.Triagem;
import br.com.sisa.triagem.domain.port.in.BuscarTriagemUseCase;
import br.com.sisa.triagem.domain.port.in.CriarTriagemUseCase;
import br.com.sisa.triagem.domain.port.in.ListarTriagensUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/triagens")
@RequiredArgsConstructor
public class TriagemController {

    private final CriarTriagemUseCase criarTriagemUseCase;
    private final BuscarTriagemUseCase buscarTriagemUseCase;
    private final ListarTriagensUseCase listarTriagensUseCase;

    @PostMapping
    public ResponseEntity<TriagemResponse> criar(@Valid @RequestBody CriarTriagemRequest request) {
        Triagem triagem = criarTriagemUseCase.criar(TriagemWebMapper.paraComando(request));
        return ResponseEntity
                .created(URI.create("/api/v1/triagens/" + triagem.getId()))
                .body(TriagemWebMapper.paraResponse(triagem));
    }

    @GetMapping("/{id}")
    public TriagemResponse buscarPorId(@PathVariable UUID id) {
        return TriagemWebMapper.paraResponse(buscarTriagemUseCase.buscarPorId(id));
    }

    @GetMapping
    public List<TriagemResponse> listar() {
        return listarTriagensUseCase.listar().stream()
                .map(TriagemWebMapper::paraResponse)
                .toList();
    }
}
