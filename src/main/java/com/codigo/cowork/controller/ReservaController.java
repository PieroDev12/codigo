package com.codigo.cowork.controller;

import com.codigo.cowork.dto.ComprobanteResponseDTO;
import com.codigo.cowork.dto.ReservaRequestDTO;
import com.codigo.cowork.dto.ReservaResponseDTO;
import com.codigo.cowork.service.ReservaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<ReservaResponseDTO> createReserva(@RequestBody ReservaRequestDTO request) {
        ReservaResponseDTO created = reservaService.createReserva(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ReservaResponseDTO getReservaById(@PathVariable Long id) {
        return reservaService.getReservaById(id);
    }

    @GetMapping
    public List<ReservaResponseDTO> getReservas(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Long salaId) {
        return reservaService.getReservasFiltered(estado, fecha, salaId);
    }

    @GetMapping("/sala/{salaId}")
    public List<ReservaResponseDTO> getReservasBySala(@PathVariable Long salaId) {
        return reservaService.getReservasBySalaId(salaId);
    }

    @PutMapping("/{id}/estado")
    public ReservaResponseDTO updateEstado(
            @PathVariable Long id,
            @RequestParam(name = "nuevoEstado") String nuevoEstado) {
        return reservaService.updateEstado(id, nuevoEstado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReserva(@PathVariable Long id) {
        reservaService.deleteReserva(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/comprobante")
    public ComprobanteResponseDTO uploadComprobante(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-Cliente-Id") String clienteId) {
        
        reservaService.getReservaById(id);

        String nombre = file.getOriginalFilename();
        long tamano = file.getSize();

        return new ComprobanteResponseDTO(nombre, tamano);
    }
}
