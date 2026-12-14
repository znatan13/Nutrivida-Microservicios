package com.nutrivida.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reserva {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "correo_usuario", nullable = false, length = 150)
    private String correoUsuario;
    @Column(name = "servicio_id", nullable = false)
    private Long servicioId;
    @Column(name = "servicio_nombre", nullable = false, length = 150)
    private String servicioNombre;
    @Column(name = "trabajador_id", nullable = false)
    private Long trabajadorId;
    @Column(name = "trabajador_nombre", nullable = false, length = 120)
    private String trabajadorNombre;
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;
    @Column(nullable = false, length = 20)
    private String estado;
}
