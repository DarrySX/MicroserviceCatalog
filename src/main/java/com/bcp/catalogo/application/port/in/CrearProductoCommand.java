package com.bcp.catalogo.application.port.in;

import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;

/**
 * Comando de entrada para dar de alta un producto. Es un contrato de la capa de
 * aplicación (no un DTO web): transporta datos ya "desempaquetados" del transporte
 * (REST, Kafka) hacia el caso de uso. La validación de negocio la hace el dominio.
 */
public record CrearProductoCommand(String nombre, TipoProducto tipo, BigDecimal tasaInteres) {
}
