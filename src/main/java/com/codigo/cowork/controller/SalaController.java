package com.codigo.cowork.controller;

import com.codigo.cowork.dto.SalaRequestDTO;
import com.codigo.cowork.dto.SalaResponseDTO;
import com.codigo.cowork.service.SalaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    @GetMapping
    public List<SalaResponseDTO> getAllSalas() {
        return salaService.getAllSalas();
    }

    @GetMapping("/{id}")
    public SalaResponseDTO getSalaById(@PathVariable Long id) {
        return salaService.getSalaById(id);
    }

    @PostMapping
    public ResponseEntity<SalaResponseDTO> createSala(@RequestBody SalaRequestDTO request) {
        SalaResponseDTO created = salaService.createSala(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public SalaResponseDTO updateSala(@PathVariable Long id, @RequestBody SalaRequestDTO request) {
        return salaService.updateSala(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSala(@PathVariable Long id) {
        salaService.deleteSala(id);
        return ResponseEntity.noContent().build();
    }
}
