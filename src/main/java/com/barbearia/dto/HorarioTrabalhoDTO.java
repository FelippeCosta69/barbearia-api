package com.barbearia.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class HorarioTrabalhoDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotNull(message = "Dia da semana é obrigatório")
        private DayOfWeek diaSemana;

        @NotNull(message = "Hora de início é obrigatória")
        private LocalTime horaInicio;

        @NotNull(message = "Hora de fim é obrigatória")
        private LocalTime horaFim;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private Long barbeiroId;
        private String barbeiroNome;
        private DayOfWeek diaSemana;
        private LocalTime horaInicio;
        private LocalTime horaFim;
    }
}
