package com.codigo.cowork.mapper;

import com.codigo.cowork.dto.SalaRequestDTO;
import com.codigo.cowork.dto.SalaResponseDTO;
import com.codigo.cowork.model.Sala;

public class SalaMapper {

    public static Sala toEntity(SalaRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Sala sala = new Sala();
        sala.setCodigo(dto.codigo());
        sala.setNombre(dto.nombre());
        sala.setCapacidad(dto.capacidad());
        sala.setUbicacion(dto.ubicacion());
        // Service will handle defaulting 'activa' if null, but we can set it here if not null
        if (dto.activa() != null) {
            sala.setActiva(dto.activa());
        }
        return sala;
    }

    public static SalaResponseDTO toResponseDTO(Sala entity) {
        if (entity == null) {
            return null;
        }
        String descripcionCorta = String.format("%s - %s (cap. %d)", 
            entity.getCodigo(), 
            entity.getNombre(), 
            entity.getCapacidad()
        );
        return new SalaResponseDTO(
            entity.getId(),
            entity.getCodigo(),
            entity.getNombre(),
            entity.getCapacidad(),
            entity.getUbicacion(),
            entity.isActiva(),
            descripcionCorta
        );
    }
}
