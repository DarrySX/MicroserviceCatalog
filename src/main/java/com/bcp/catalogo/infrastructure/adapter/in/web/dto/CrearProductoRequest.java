package com.bcp.catalogo.infrastructure.adapter.in.web.dto;

import com.bcp.catalogo.domain.model.TipoProducto;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * DTO de entrada para dar de alta un producto. Es el contrato público del API,
 * independiente del dominio y de la entidad JPA. La validación sintáctica se hace
 * aquí (Bean Validation, falla rápido con 400); la de negocio, en el dominio.
 */
public record CrearProductoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotNull(message = "El tipo es obligatorio")
        TipoProducto tipo,

        @NotNull(message = "La tasa de interés es obligatoria")
        @DecimalMin(value = "0.0", message = "La tasa de interés no puede ser negativa")
        @DecimalMax(value = "1.0", message = "La tasa de interés no puede superar el 100% (1.0)")
        BigDecimal tasaInteres) {
}
