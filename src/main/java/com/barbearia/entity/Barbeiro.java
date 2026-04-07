package com.barbearia.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "barbeiros")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Barbeiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Column(nullable = false)
    private String nome;

    @Column(unique = true)
    private String telefone;

    private String especialidade;

    @OneToMany(mappedBy = "barbeiro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HorarioTrabalho> horariosTrabalho = new ArrayList<>();

    @OneToMany(mappedBy = "barbeiro", cascade = CascadeType.ALL)
    private List<Agendamento> agendamentos = new ArrayList<>();
}
