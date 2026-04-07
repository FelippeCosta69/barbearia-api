package com.barbearia.dto;

import com.barbearia.enums.StatusAgendamento;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

public class AgendamentoDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotNull(message = "Id do barbeiro é obrigatório")
        private Long barbeiroId;

        @NotNull(message = "Id do cliente é obrigatório")
        private Long clienteId;

        @NotNull(message = "Data e hora são obrigatórios")
        @Future(message = "O agendamento deve ser para uma data futura")
        private LocalDateTime dataHora;

        @NotNull(message = "Duração é obrigatória")
        @Min(value = 15, message = "Duração mínima é de 15 minutos")
        private Integer duracaoMinutos;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private Long barbeiroId;
        private String barbeiroNome;
        private Long clienteId;
        private String clienteNome;
        private LocalDateTime dataHora;
        private LocalDateTime dataHoraFim;
        private Integer duracaoMinutos;
        private StatusAgendamento status;
    }
}
