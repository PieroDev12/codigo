package com.codigo.cowork.repository;

import com.codigo.cowork.model.Sala;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class SalaRepository {
    private final List<Sala> salas = new CopyOnWriteArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public List<Sala> findAll() {
        return salas;
    }

    public Optional<Sala> findById(Long id) {
        return salas.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();
    }

    public Sala save(Sala sala) {
        if (sala.getId() == null) {
            sala.setId(idSequence.incrementAndGet());
            salas.add(sala);
        } else {
            findById(sala.getId()).ifPresent(existing -> {
                existing.setCodigo(sala.getCodigo());
                existing.setNombre(sala.getNombre());
                existing.setCapacidad(sala.getCapacidad());
                existing.setUbicacion(sala.getUbicacion());
                existing.setActiva(sala.isActiva());
            });
        }
        return sala;
    }

    public boolean deleteById(Long id) {
        return salas.removeIf(s -> s.getId().equals(id));
    }
}
