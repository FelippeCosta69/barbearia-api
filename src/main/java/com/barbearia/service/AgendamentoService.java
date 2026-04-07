package com.barbearia.service;

import com.barbearia.dto.AgendamentoDTO;
import com.barbearia.entity.Agendamento;
import com.barbearia.entity.Barbeiro;
import com.barbearia.entity.Cliente;
import com.barbearia.enums.StatusAgendamento;
import com.barbearia.exception.ConflitoDeHorarioException;
import com.barbearia.exception.RecursoNaoEncontradoException;
import com.barbearia.repository.AgendamentoRepository;
import com.barbearia.repository.HorarioTrabalhoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final HorarioTrabalhoRepository horarioTrabalhoRepository;
    private final BarbeiroService barbeiroService;
    private final ClienteService clienteService;

    @Transactional
    public AgendamentoDTO.Response criar(AgendamentoDTO.Request request) {
        Barbeiro barbeiro = barbeiroService.buscarEntidade(request.getBarbeiroId());
        Cliente cliente = clienteService.buscarEntidade(request.getClienteId());

        validarDentroDoHorarioDeTrabalho(barbeiro.getId(), request.getDataHora(), request.getDuracaoMinutos());
        validarConflito(barbeiro.getId(), request.getDataHora(), request.getDuracaoMinutos(), null);

        Agendamento agendamento = Agendamento.builder()
                .barbeiro(barbeiro)
                .cliente(cliente)
                .dataHora(request.getDataHora())
                .duracaoMinutos(request.getDuracaoMinutos())
                .status(StatusAgendamento.AGENDADO)
                .build();

        return toResponse(agendamentoRepository.save(agendamento));
    }

    @Transactional(readOnly = true)
    public List<AgendamentoDTO.Response> listarTodos() {
        return agendamentoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AgendamentoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<AgendamentoDTO.Response> listarPorBarbeiro(Long barbeiroId) {
        barbeiroService.buscarEntidade(barbeiroId);
        return agendamentoRepository.findByBarbeiroId(barbeiroId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AgendamentoDTO.Response> listarPorCliente(Long clienteId) {
        clienteService.buscarEntidade(clienteId);
        return agendamentoRepository.findByClienteId(clienteId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AgendamentoDTO.Response atualizar(Long id, AgendamentoDTO.Request request) {
        Agendamento agendamento = buscarEntidade(id);

        if (agendamento.getStatus() == StatusAgendamento.CANCELADO ||
            agendamento.getStatus() == StatusAgendamento.CONCLUIDO) {
            throw new IllegalArgumentException(
                "Não é possível alterar um agendamento com status: " + agendamento.getStatus());
        }

        Barbeiro barbeiro = barbeiroService.buscarEntidade(request.getBarbeiroId());
        Cliente cliente = clienteService.buscarEntidade(request.getClienteId());

        validarDentroDoHorarioDeTrabalho(barbeiro.getId(), request.getDataHora(), request.getDuracaoMinutos());
        validarConflito(barbeiro.getId(), request.getDataHora(), request.getDuracaoMinutos(), id);

        agendamento.setBarbeiro(barbeiro);
        agendamento.setCliente(cliente);
        agendamento.setDataHora(request.getDataHora());
        agendamento.setDuracaoMinutos(request.getDuracaoMinutos());

        return toResponse(agendamentoRepository.save(agendamento));
    }

    @Transactional
    public AgendamentoDTO.Response cancelar(Long id) {
        Agendamento agendamento = buscarEntidade(id);

        if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
            throw new IllegalArgumentException("Agendamento já está cancelado");
        }
        if (agendamento.getStatus() == StatusAgendamento.CONCLUIDO) {
            throw new IllegalArgumentException("Não é possível cancelar um agendamento concluído");
        }

        agendamento.setStatus(StatusAgendamento.CANCELADO);
        return toResponse(agendamentoRepository.save(agendamento));
    }

    @Transactional
    public AgendamentoDTO.Response concluir(Long id) {
        Agendamento agendamento = buscarEntidade(id);

        if (agendamento.getStatus() != StatusAgendamento.AGENDADO &&
            agendamento.getStatus() != StatusAgendamento.CONFIRMADO) {
            throw new IllegalArgumentException(
                "Apenas agendamentos com status AGENDADO ou CONFIRMADO podem ser concluídos");
        }

        agendamento.setStatus(StatusAgendamento.CONCLUIDO);
        return toResponse(agendamentoRepository.save(agendamento));
    }

    @Transactional
    public void deletar(Long id) {
        agendamentoRepository.delete(buscarEntidade(id));
    }


    private void validarConflito(Long barbeiroId, LocalDateTime dataHora,
                                  Integer duracao, Long agendamentoIdIgnorar) {
        boolean conflito = agendamentoRepository.existeConflito(
                barbeiroId, dataHora, duracao, agendamentoIdIgnorar);

        if (conflito) {
            LocalDateTime fim = dataHora.plusMinutes(duracao);
            throw new ConflitoDeHorarioException(
                String.format("O barbeiro já possui um agendamento entre %s e %s",
                    dataHora, fim));
        }
    }


    private void validarDentroDoHorarioDeTrabalho(Long barbeiroId,
                                                   LocalDateTime dataHora,
                                                   Integer duracao) {
        var diaSemana = dataHora.getDayOfWeek();
        var horario = horarioTrabalhoRepository
                .findByBarbeiroIdAndDiaSemana(barbeiroId, diaSemana)
                .orElseThrow(() -> new IllegalArgumentException(
                    "O barbeiro não trabalha no dia: " + diaSemana));

        var horaInicio = dataHora.toLocalTime();
        var horaFim = horaInicio.plusMinutes(duracao);

        if (horaInicio.isBefore(horario.getHoraInicio()) || horaFim.isAfter(horario.getHoraFim())) {
            throw new IllegalArgumentException(
                String.format("Horário fora do expediente do barbeiro. Expediente: %s às %s",
                    horario.getHoraInicio(), horario.getHoraFim()));
        }
    }

    private Agendamento buscarEntidade(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado com id: " + id));
    }

    private AgendamentoDTO.Response toResponse(Agendamento a) {
        return AgendamentoDTO.Response.builder()
                .id(a.getId())
                .barbeiroId(a.getBarbeiro().getId())
                .barbeiroNome(a.getBarbeiro().getNome())
                .clienteId(a.getCliente().getId())
                .clienteNome(a.getCliente().getNome())
                .dataHora(a.getDataHora())
                .dataHoraFim(a.getDataHoraFim())
                .duracaoMinutos(a.getDuracaoMinutos())
                .status(a.getStatus())
                .build();
    }
}
