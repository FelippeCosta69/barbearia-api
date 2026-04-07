package com.barbearia;

import com.barbearia.entity.*;
import com.barbearia.enums.StatusAgendamento;
import com.barbearia.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final BarbeiroRepository barbeiroRepository;
    private final ClienteRepository clienteRepository;
    private final HorarioTrabalhoRepository horarioRepository;
    private final AgendamentoRepository agendamentoRepository;

    @Override
    public void run(String... args) {
        log.info("Carregando dados de exemplo...");

        // Barbeiros
        Barbeiro joao = barbeiroRepository.save(Barbeiro.builder()
                .nome("João Silva")
                .telefone("62999991111")
                .especialidade("Degradê e barba")
                .build());

        Barbeiro carlos = barbeiroRepository.save(Barbeiro.builder()
                .nome("Carlos Souza")
                .telefone("62999992222")
                .especialidade("Corte clássico")
                .build());

        // Horários de trabalho
        for (DayOfWeek dia : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY}) {
            horarioRepository.save(HorarioTrabalho.builder()
                    .barbeiro(joao)
                    .diaSemana(dia)
                    .horaInicio(LocalTime.of(9, 0))
                    .horaFim(LocalTime.of(18, 0))
                    .build());
            horarioRepository.save(HorarioTrabalho.builder()
                    .barbeiro(carlos)
                    .diaSemana(dia)
                    .horaInicio(LocalTime.of(10, 0))
                    .horaFim(LocalTime.of(19, 0))
                    .build());
        }

        // Clientes
        Cliente ana = clienteRepository.save(Cliente.builder()
                .nome("Ana Pereira")
                .telefone("62988881111")
                .email("ana@email.com")
                .build());

        Cliente pedro = clienteRepository.save(Cliente.builder()
                .nome("Pedro Lima")
                .telefone("62988882222")
                .email("pedro@email.com")
                .build());

        // Agendamentos de exemplo (próxima segunda-feira)
        LocalDateTime proximaSegunda = LocalDateTime.now()
                .with(java.time.temporal.TemporalAdjusters.next(DayOfWeek.MONDAY))
                .withHour(9).withMinute(0).withSecond(0).withNano(0);

        agendamentoRepository.save(Agendamento.builder()
                .barbeiro(joao)
                .cliente(ana)
                .dataHora(proximaSegunda)
                .duracaoMinutos(30)
                .status(StatusAgendamento.AGENDADO)
                .build());

        agendamentoRepository.save(Agendamento.builder()
                .barbeiro(joao)
                .cliente(pedro)
                .dataHora(proximaSegunda.plusMinutes(30))
                .duracaoMinutos(45)
                .status(StatusAgendamento.CONFIRMADO)
                .build());

        log.info("Dados carregados com sucesso!");
        log.info("Barbeiros: {}, Clientes: {}, Agendamentos: {}",
                barbeiroRepository.count(),
                clienteRepository.count(),
                agendamentoRepository.count());
    }
}
