package com.barbearia.service;

import com.barbearia.dto.ClienteDTO;
import com.barbearia.entity.Cliente;
import com.barbearia.exception.RecursoNaoEncontradoException;
import com.barbearia.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional
    public ClienteDTO.Response criar(ClienteDTO.Request request) {
        if (request.getEmail() != null && clienteRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Já existe um cliente com o e-mail: " + request.getEmail());
        }
        if (request.getTelefone() != null && clienteRepository.existsByTelefone(request.getTelefone())) {
            throw new IllegalArgumentException("Já existe um cliente com o telefone: " + request.getTelefone());
        }

        Cliente cliente = Cliente.builder()
                .nome(request.getNome())
                .telefone(request.getTelefone())
                .email(request.getEmail())
                .build();

        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional(readOnly = true)
    public List<ClienteDTO.Response> listarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClienteDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public ClienteDTO.Response atualizar(Long id, ClienteDTO.Request request) {
        Cliente cliente = buscarEntidade(id);

        if (request.getEmail() != null
                && !request.getEmail().equals(cliente.getEmail())
                && clienteRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Já existe um cliente com o e-mail: " + request.getEmail());
        }

        cliente.setNome(request.getNome());
        cliente.setTelefone(request.getTelefone());
        cliente.setEmail(request.getEmail());

        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void deletar(Long id) {
        clienteRepository.delete(buscarEntidade(id));
    }

    public Cliente buscarEntidade(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado com id: " + id));
    }

    private ClienteDTO.Response toResponse(Cliente c) {
        return ClienteDTO.Response.builder()
                .id(c.getId())
                .nome(c.getNome())
                .telefone(c.getTelefone())
                .email(c.getEmail())
                .build();
    }
}
