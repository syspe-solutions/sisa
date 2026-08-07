package br.com.sisa.triagem.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.triagem.domain.model.Triagem;
import br.com.sisa.triagem.domain.port.out.TriagemRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class TriagemPersistenceAdapter implements TriagemRepository {

    private final TriagemJpaRepository triagemJpaRepository;

    @Override
    public Triagem salvar(Triagem triagem) {
        TriagemJpaEntity entidade = TriagemPersistenceMapper.paraEntidade(triagem);
        TriagemJpaEntity salva = triagemJpaRepository.save(entidade);
        return TriagemPersistenceMapper.paraDominio(salva);
    }

    @Override
    public Optional<Triagem> buscarPorId(UUID id) {
        return triagemJpaRepository.findById(id).map(TriagemPersistenceMapper::paraDominio);
    }

    @Override
    public List<Triagem> listarTodas() {
        return triagemJpaRepository.findAll().stream()
                .map(TriagemPersistenceMapper::paraDominio)
                .toList();
    }
}
