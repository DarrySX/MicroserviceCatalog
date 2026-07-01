package com.bcp.catalogo.application.port.in;

import com.bcp.catalogo.domain.model.Producto;
import java.util.UUID;

/**
 * Puerto de entrada: activar o desactivar un producto del catálogo.
 * Separado de la creación y la consulta para respetar ISP (interfaces pequeñas).
 */
public interface CambiarEstadoProductoUseCase {

    Producto activar(UUID id);

    Producto desactivar(UUID id);
}
