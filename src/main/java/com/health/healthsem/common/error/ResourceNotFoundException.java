package com.health.healthsem.common.error;

import java.util.UUID;

/**
 * Se traduce a un 404 en {@link GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, UUID id) {
        super("%s con id %s no existe".formatted(resource, id));
    }
}
