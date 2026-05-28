package com.codigo.cowork.service;

import com.codigo.cowork.dto.ReservaRequestDTO;
import com.codigo.cowork.dto.ReservaResponseDTO;
import com.codigo.cowork.mapper.ReservaMapper;
import com.codigo.cowork.model.Reserva;
import com.codigo.cowork.model.Sala;
import com.codigo.cowork.repository.ReservaRepository;
import com.codigo.cowork.repository.SalaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class ReservaService {

    private static final Set<String> ESTADOS_PERMITIDOS = Set.of("PENDIENTE", "CONFIRMADA", "CANCELADA");

    private final ReservaRepository reservaRepository;
    private final SalaRepository salaRepository;

    public ReservaService(ReservaRepository reservaRepository, SalaRepository salaRepository) {
        this.reservaRepository = reservaRepository;
        this.salaRepository = salaRepository;
    }

    public List<ReservaResponseDTO> getAllReservas() {
        return reservaRepository.findAll().stream()
                .map(ReservaMapper::toResponseDTO)
                .toList();
    }

    public ReservaResponseDTO getReservaById(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada con ID: " + id));
        return ReservaMapper.toResponseDTO(reserva);
    }

    public ReservaResponseDTO createReserva(ReservaRequestDTO request) {
        Sala sala = salaRepository.findById(request.salaId())
                .orElseThrow(() -> new RuntimeException("No se puede crear la reserva. La sala con ID " + request.salaId() + " no existe."));
        
        if (!sala.isActiva()) {
            throw new RuntimeException("No se puede crear la reserva. La sala con ID " + request.salaId() + " no está activa.");
        }

        Reserva reserva = ReservaMapper.toEntity(request);
        
        reserva.setEstado("PENDIENTE");

        Reserva saved = reservaRepository.save(reserva);
        return ReservaMapper.toResponseDTO(saved);
    }

    public List<ReservaResponseDTO> getReservasFiltered(String estado, LocalDate fecha, Long salaId) {
       
        return reservaRepository.findAll().stream()
                .filter(r -> estado == null || r.getEstado().equalsIgnoreCase(estado.trim()))
                .filter(r -> fecha == null || r.getFecha().equals(fecha))
                .filter(r -> salaId == null || r.getSalaId().equals(salaId))
                .map(ReservaMapper::toResponseDTO)
                .toList();
    }

    public List<ReservaResponseDTO> getReservasBySalaId(Long salaId) {
        return reservaRepository.findAll().stream()
                .filter(r -> r.getSalaId().equals(salaId))
                .map(ReservaMapper::toResponseDTO)
                .toList();
    }

    public ReservaResponseDTO updateEstado(Long id, String nuevoEstado) {
        if (nuevoEstado == null) {
            throw new RuntimeException("El nuevo estado no puede ser nulo.");
        }

        String normalizedEstado = nuevoEstado.trim().toUpperCase();

        if (!ESTADOS_PERMITIDOS.contains(normalizedEstado)) {
            throw new RuntimeException("Estado no permitido: " + nuevoEstado + ". Los estados válidos son: PENDIENTE, CONFIRMADA, CANCELADA.");
        }

        Reserva existing = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada con ID: " + id));

        existing.setEstado(normalizedEstado);
        Reserva saved = reservaRepository.save(existing);
        return ReservaMapper.toResponseDTO(saved);
    }

    public void deleteReserva(Long id) {
        if (!reservaRepository.deleteById(id)) {
            throw new RuntimeException("Reserva no encontrada con ID: " + id);
        }
    }
}
