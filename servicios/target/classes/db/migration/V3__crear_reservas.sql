CREATE TABLE reservas (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    correo_usuario VARCHAR(150) NOT NULL,
    servicio_id BIGINT NOT NULL,
    servicio_nombre VARCHAR(150) NOT NULL,
    trabajador_id BIGINT NOT NULL,
    trabajador_nombre VARCHAR(120) NOT NULL,
    fecha_hora DATETIME NOT NULL,
    estado VARCHAR(20) NOT NULL
);
CREATE INDEX idx_reservas_usuario ON reservas(correo_usuario);
