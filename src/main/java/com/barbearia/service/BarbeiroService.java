package com.barbearia.service;

import com.barbearia.dto.BarbeiroDTO;
import com.barbearia.entity.Barbeiro;
import com.barbearia.exception.RecursoNaoEncontradoException;
import com.barbearia.repository.BarbeiroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BarbeiroService {

    private final BarbeiroRepository barbeiroRepository;

    @Transactional
    public BarbeiroDTO.Response criar(BarbeiroDTO.Request request) {
        if (request.getTelefone() != null && barbeiroRepository.existsByTelefone(request.getTelefone())) {
            throw new IllegalArgumentException("Já existe um barbeiro com o telefone: " + request.getTelefone());
        }

        Barbeiro barbeiro = Barbeiro.builder()
                .nome(request.getNome())
                .telefone(request.getTelefone())
                .especialidade(request.getEspecialidade())
                .build();

        return toResponse(barbeiroRepository.save(barbeiro));
    }

    @Transactional(readOnly = true)
    public List<BarbeiroDTO.Response> listarTodos() {
        return barbeiroRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BarbeiroDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public BarbeiroDTO.Response atualizar(Long id, BarbeiroDTO.Request request) {
        Barbeiro barbeiro = buscarEntidade(id);

        if (request.getTelefone() != null
                && !request.getTelefone().equals(barbeiro.getTelefone())
                && barbeiroRepository.existsByTelefone(request.getTelefone())) {
            throw new IllegalArgumentException("Já existe um barbeiro com o telefone: " + request.getTelefone());
        }

        barbeiro.setNome(request.getNome());
        barbeiro.setTelefone(request.getTelefone());
        barbeiro.setEspecialidade(request.getEspecialidade());

        return toResponse(barbeiroRepository.save(barbeiro));
    }

    @Transactional
    public void deletar(Long id) {
        Barbeiro barbeiro = buscarEntidade(id);
        barbeiroRepository.delete(barbeiro);
    }

    public Barbeiro buscarEntidade(Long id) {
        return barbeiroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Barbeiro não encontrado com id: " + id));
    }

    private BarbeiroDTO.Response toResponse(Barbeiro b) {
        return BarbeiroDTO.Response.builder()
                .id(b.getId())
                .nome(b.getNome())
                .telefone(b.getTelefone())
                .especialidade(b.getEspecialidade())
                .build();
    }
}
