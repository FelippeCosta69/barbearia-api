package com.barbearia.controller;

import com.barbearia.dto.BarbeiroDTO;
import com.barbearia.service.BarbeiroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/barbeiros")
@RequiredArgsConstructor
public class BarbeiroController {

    private final BarbeiroService barbeiroService;

    @PostMapping
    public ResponseEntity<BarbeiroDTO.Response> criar(@Valid @RequestBody BarbeiroDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(barbeiroService.criar(request));
    }

    @GetMapping
    public ResponseEntity<List<BarbeiroDTO.Response>> listarTodos() {
        return ResponseEntity.ok(barbeiroService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BarbeiroDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(barbeiroService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BarbeiroDTO.Response> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody BarbeiroDTO.Request request) {
        return ResponseEntity.ok(barbeiroService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        barbeiroService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
