package com.nutrivida.backend.repository;

import com.nutrivida.backend.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByCorreoUsuarioOrderByFechaHoraAsc(String correoUsuario);
    Optional<Reserva> findByIdAndCorreoUsuario(Long id, String correoUsuario);
    boolean existsByTrabajadorIdAndFechaHoraAndEstado(Long trabajadorId, java.time.LocalDateTime fechaHora, String estado);
}
