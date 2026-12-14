package com.nutrivida.backend.controller;

import com.nutrivida.backend.dto.ReservaRequest;
import com.nutrivida.backend.model.Reserva;
import com.nutrivida.backend.repository.ReservaRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {
    private final ReservaRepository repository;

    @GetMapping("/mis-reservas")
    public List<Reserva> misReservas(Principal principal) {
        return repository.findByCorreoUsuarioOrderByFechaHoraAsc(principal.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reserva crear(@Valid @RequestBody ReservaRequest request, Principal principal) {
        if (!request.fechaHora().isAfter(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha debe ser futura");
        if (repository.existsByTrabajadorIdAndFechaHoraAndEstado(request.trabajadorId(), request.fechaHora(), "RESERVADA"))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese profesional ya tiene una reserva en ese horario");
        return repository.save(Reserva.builder()
            .correoUsuario(principal.getName())
            .servicioId(request.servicioId())
            .servicioNombre(request.servicioNombre())
            .trabajadorId(request.trabajadorId())
            .trabajadorNombre(request.trabajadorNombre())
            .fechaHora(request.fechaHora())
            .estado("RESERVADA")
            .build());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable Long id, Principal principal) {
        Reserva reserva = repository.findByIdAndCorreoUsuario(id, principal.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
        reserva.setEstado("CANCELADA");
        repository.save(reserva);
    }
}
