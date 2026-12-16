package com.health.healthsem.common;

import java.util.List;

/**
 * Respuesta paginada generica. No depende de Spring Data para que el contrato
 * del API no cambie si manana sustituyes el repositorio en memoria por JPA.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {

    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }
}
