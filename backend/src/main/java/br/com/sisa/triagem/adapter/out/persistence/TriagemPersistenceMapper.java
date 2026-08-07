package br.com.sisa.triagem.adapter.out.persistence;

import br.com.sisa.triagem.domain.model.Triagem;

final class TriagemPersistenceMapper {

    private TriagemPersistenceMapper() {
    }

    static TriagemJpaEntity paraEntidade(Triagem triagem) {
        return new TriagemJpaEntity(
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

    static Triagem paraDominio(TriagemJpaEntity entidade) {
        return Triagem.restaurar(
                entidade.getId(),
                entidade.getPacienteNome(),
                entidade.getNumeroAtendimento(),
                entidade.getIdade(),
                entidade.getSexo(),
                entidade.getChegadaEm(),
                entidade.getQueixaPrincipal(),
                entidade.getClassificacaoCor(),
                entidade.getFluxograma(),
                entidade.getProfissionalNome(),
                entidade.getProfissionalCoren(),
                entidade.getClassificadaEm());
    }
}
