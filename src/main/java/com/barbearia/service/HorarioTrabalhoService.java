package com.barbearia.service;

import com.barbearia.dto.HorarioTrabalhoDTO;
import com.barbearia.entity.Barbeiro;
import com.barbearia.entity.HorarioTrabalho;
import com.barbearia.exception.RecursoNaoEncontradoException;
import com.barbearia.repository.HorarioTrabalhoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HorarioTrabalhoService {

    private final HorarioTrabalhoRepository horarioRepository;
    private final BarbeiroService barbeiroService;

    @Transactional
    public HorarioTrabalhoDTO.Response criar(Long barbeiroId, HorarioTrabalhoDTO.Request request) {
        if (request.getHoraFim().isBefore(request.getHoraInicio()) ||
            request.getHoraFim().equals(request.getHoraInicio())) {
            throw new IllegalArgumentException("Hora de fim deve ser posterior à hora de início");
        }

        horarioRepository.findByBarbeiroIdAndDiaSemana(barbeiroId, request.getDiaSemana())
                .ifPresent(h -> { throw new IllegalArgumentException(
                        "Barbeiro já possui horário cadastrado para " + request.getDiaSemana()); });

        Barbeiro barbeiro = barbeiroService.buscarEntidade(barbeiroId);

        HorarioTrabalho horario = HorarioTrabalho.builder()
                .barbeiro(barbeiro)
                .diaSemana(request.getDiaSemana())
                .horaInicio(request.getHoraInicio())
                .horaFim(request.getHoraFim())
                .build();

        return toResponse(horarioRepository.save(horario));
    }

    @Transactional(readOnly = true)
    public List<HorarioTrabalhoDTO.Response> listarPorBarbeiro(Long barbeiroId) {
        barbeiroService.buscarEntidade(barbeiroId);
        return horarioRepository.findByBarbeiroId(barbeiroId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public HorarioTrabalhoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public HorarioTrabalhoDTO.Response atualizar(Long id, HorarioTrabalhoDTO.Request request) {
        if (request.getHoraFim().isBefore(request.getHoraInicio()) ||
            request.getHoraFim().equals(request.getHoraInicio())) {
            throw new IllegalArgumentException("Hora de fim deve ser posterior à hora de início");
        }

        HorarioTrabalho horario = buscarEntidade(id);
        horario.setDiaSemana(request.getDiaSemana());
        horario.setHoraInicio(request.getHoraInicio());
        horario.setHoraFim(request.getHoraFim());

        return toResponse(horarioRepository.save(horario));
    }

    @Transactional
    public void deletar(Long id) {
        horarioRepository.delete(buscarEntidade(id));
    }

    private HorarioTrabalho buscarEntidade(Long id) {
        return horarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Horário não encontrado com id: " + id));
    }

    private HorarioTrabalhoDTO.Response toResponse(HorarioTrabalho h) {
        return HorarioTrabalhoDTO.Response.builder()
                .id(h.getId())
                .barbeiroId(h.getBarbeiro().getId())
                .barbeiroNome(h.getBarbeiro().getNome())
                .diaSemana(h.getDiaSemana())
                .horaInicio(h.getHoraInicio())
                .horaFim(h.getHoraFim())
                .build();
    }
}
