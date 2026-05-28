package com.codigo.cowork.service;

import com.codigo.cowork.dto.SalaRequestDTO;
import com.codigo.cowork.dto.SalaResponseDTO;
import com.codigo.cowork.mapper.SalaMapper;
import com.codigo.cowork.model.Sala;
import com.codigo.cowork.repository.ReservaRepository;
import com.codigo.cowork.repository.SalaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalaService {

    private final SalaRepository salaRepository;
    private final ReservaRepository reservaRepository;

    public SalaService(SalaRepository salaRepository, ReservaRepository reservaRepository) {
        this.salaRepository = salaRepository;
        this.reservaRepository = reservaRepository;
    }

    public List<SalaResponseDTO> getAllSalas() {
        return salaRepository.findAll().stream()
                .map(SalaMapper::toResponseDTO)
                .toList();
    }

    public SalaResponseDTO getSalaById(Long id) {
        Sala sala = salaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sala no encontrada con ID: " + id));
        return SalaMapper.toResponseDTO(sala);
    }

    public SalaResponseDTO createSala(SalaRequestDTO request) {
        Sala sala = SalaMapper.toEntity(request);
        if (request.activa() == null) {
            sala.setActiva(true);
        }
        Sala saved = salaRepository.save(sala);
        return SalaMapper.toResponseDTO(saved);
    }

    public SalaResponseDTO updateSala(Long id, SalaRequestDTO request) {
        Sala existing = salaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sala no encontrada con ID: " + id));

        existing.setCodigo(request.codigo());
        existing.setNombre(request.nombre());
        existing.setCapacidad(request.capacidad());
        existing.setUbicacion(request.ubicacion());
        if (request.activa() != null) {
            existing.setActiva(request.activa());
        }

        Sala saved = salaRepository.save(existing);
        return SalaMapper.toResponseDTO(saved);
    }

    public void deleteSala(Long id) {
        if (!salaRepository.deleteById(id)) {
            throw new RuntimeException("Sala no encontrada con ID: " + id);
        }
        reservaRepository.deleteBySalaId(id);
    }
}
