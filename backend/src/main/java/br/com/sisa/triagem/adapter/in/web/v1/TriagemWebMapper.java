package br.com.sisa.triagem.adapter.in.web.v1;

import br.com.sisa.triagem.adapter.in.web.v1.dto.CriarTriagemRequest;
import br.com.sisa.triagem.adapter.in.web.v1.dto.TriagemResponse;
import br.com.sisa.triagem.domain.model.Triagem;
import br.com.sisa.triagem.domain.port.in.CriarTriagemCommand;

final class TriagemWebMapper {

    private TriagemWebMapper() {
    }

    static CriarTriagemCommand paraComando(CriarTriagemRequest request) {
        return new CriarTriagemCommand(
                request.pacienteNome(),
                request.numeroAtendimento(),
                request.idade(),
                request.sexo(),
                request.chegadaEm(),
                request.queixaPrincipal(),
                request.classificacaoCor(),
                request.fluxograma(),
                request.profissionalNome(),
                request.profissionalCoren());
    }

    static TriagemResponse paraResponse(Triagem triagem) {
        return new TriagemResponse(
                triagem.getId(),
                triagem.getPacienteNome(),
                triagem.getNumeroAtendimento(),
                triagem.getIdade(),
                triagem.getSexo(),
                triagem.getChegadaEm(),
                triagem.getQueixaPrincipal(),
                triagem.getClassificacaoCor(),
                triagem.getFluxograma(),
                triagem.getProfissionalNome(),
                triagem.getProfissionalCoren(),
                triagem.getClassificadaEm());
    }
}
