package com.codigo.cowork.repository;

import com.codigo.cowork.model.Reserva;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ReservaRepository {
    private final List<Reserva> reservas = new CopyOnWriteArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public List<Reserva> findAll() {
        return reservas;
    }

    public Optional<Reserva> findById(Long id) {
        return reservas.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();
    }

    public Reserva save(Reserva reserva) {
        if (reserva.getId() == null) {
            reserva.setId(idSequence.incrementAndGet());
            reservas.add(reserva);
        } else {
            findById(reserva.getId()).ifPresent(existing -> {
                existing.setSalaId(reserva.getSalaId());
                existing.setResponsable(reserva.getResponsable());
                existing.setEmail(reserva.getEmail());
                existing.setFecha(reserva.getFecha());
                existing.setHoraInicio(reserva.getHoraInicio());
                existing.setHoraFin(reserva.getHoraFin());
                existing.setEstado(reserva.getEstado());
                existing.setPasswordInterno(reserva.getPasswordInterno());
            });
        }
        return reserva;
    }

    public boolean deleteById(Long id) {
        return reservas.removeIf(r -> r.getId().equals(id));
    }

    public void deleteBySalaId(Long salaId) {
        reservas.removeIf(r -> r.getSalaId().equals(salaId));
    }
}
