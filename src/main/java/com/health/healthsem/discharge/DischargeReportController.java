package com.health.healthsem.discharge;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.health.healthsem.common.PageResponse;
import com.health.healthsem.discharge.dto.DischargeReportRequest;
import com.health.healthsem.discharge.dto.DischargeReportResponse;
import com.health.healthsem.discharge.dto.DischargeReportSummaryResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Capa HTTP del recurso de informes de alta hospitalaria, versionada en
 * /api/v1 desde el primer dia.
 */
@RestController
@RequestMapping("/api/v1/discharge-reports")
@Tag(name = "Informes de alta hospitalaria", description = "Intercambio de informes de alta entre centros sanitarios")
public class DischargeReportController {

    private final DischargeReportService service;

    public DischargeReportController(DischargeReportService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista los informes de alta de forma paginada (resumen)")
    public PageResponse<DischargeReportSummaryResponse> list(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "la pagina no puede ser negativa") int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "el tamano de pagina debe ser al menos 1")
            @Max(value = 100, message = "el tamano de pagina no puede superar 100") int size
    ) {
        return service.list(page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un informe de alta completo por su identificador")
    public DischargeReportResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    @Operation(summary = "Registra un nuevo informe de alta")
    public ResponseEntity<DischargeReportResponse> create(@Valid @RequestBody DischargeReportRequest request) {
        DischargeReportResponse created = service.create(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(created.id())
                        .toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un informe de alta existente")
    public DischargeReportResponse update(@PathVariable UUID id, @Valid @RequestBody DischargeReportRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un informe de alta")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
