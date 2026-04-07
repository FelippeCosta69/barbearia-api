package com.barbearia.controller;

import com.barbearia.dto.HorarioTrabalhoDTO;
import com.barbearia.service.HorarioTrabalhoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HorarioTrabalhoController {

    private final HorarioTrabalhoService horarioTrabalhoService;


    @PostMapping("/barbeiros/{barbeiroId}/horarios")
    public ResponseEntity<HorarioTrabalhoDTO.Response> criar(
            @PathVariable Long barbeiroId,
            @Valid @RequestBody HorarioTrabalhoDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(horarioTrabalhoService.criar(barbeiroId, request));
    }


    @GetMapping("/barbeiros/{barbeiroId}/horarios")
    public ResponseEntity<List<HorarioTrabalhoDTO.Response>> listarPorBarbeiro(
            @PathVariable Long barbeiroId) {
        return ResponseEntity.ok(horarioTrabalhoService.listarPorBarbeiro(barbeiroId));
    }


    @GetMapping("/horarios/{id}")
    public ResponseEntity<HorarioTrabalhoDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(horarioTrabalhoService.buscarPorId(id));
    }


    @PutMapping("/horarios/{id}")
    public ResponseEntity<HorarioTrabalhoDTO.Response> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody HorarioTrabalhoDTO.Request request) {
        return ResponseEntity.ok(horarioTrabalhoService.atualizar(id, request));
    }


    @DeleteMapping("/horarios/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        horarioTrabalhoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
