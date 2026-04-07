package com.barbearia.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

public class BarbeiroDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank(message = "Nome é obrigatório")
        private String nome;
        private String telefone;
        private String especialidade;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String nome;
        private String telefone;
        private String especialidade;
    }
}
