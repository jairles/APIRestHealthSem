package com.health.healthsem.discharge;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.health.healthsem.common.PageResponse;
import com.health.healthsem.common.error.ResourceNotFoundException;
import com.health.healthsem.discharge.dto.DischargeReportRequest;
import com.health.healthsem.discharge.dto.DischargeReportResponse;
import com.health.healthsem.discharge.dto.DischargeReportSummaryResponse;

/**
 * Logica de negocio de los informes de alta. Los controladores no hablan con
 * el repositorio directamente: toda regla pasa por aqui.
 */
@Service
public class DischargeReportService {

    private static final String RESOURCE = "Informe de alta hospitalaria";

    private final DischargeReportRepository repository;

    public DischargeReportService(DischargeReportRepository repository) {
        this.repository = repository;
    }

    public PageResponse<DischargeReportSummaryResponse> list(int page, int size) {
        List<DischargeReport> all = repository.findAll();

        long offset = (long) page * size;
        int from = (int) Math.min(offset, all.size());
        int to = (int) Math.min(offset + size, all.size());

        List<DischargeReportSummaryResponse> content = all.subList(from, to).stream()
                .map(DischargeReportMapper::toSummary)
                .toList();

        return PageResponse.of(content, page, size, all.size());
    }

    public DischargeReportResponse get(UUID id) {
        return repository.findById(id)
                .map(DischargeReportMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE, id));
    }

    public DischargeReportResponse create(DischargeReportRequest request) {
        DischargeReport report = DischargeReportMapper.toDomain(request);
        return DischargeReportMapper.toResponse(repository.save(report));
    }

    public DischargeReportResponse update(UUID id, DischargeReportRequest request) {
        DischargeReport content = DischargeReportMapper.toDomain(request);
        return repository.update(id, current -> current.withContent(
                        content.document(),
                        content.issuingInstitution(),
                        content.patient(),
                        content.careProcess()
                ))
                .map(DischargeReportMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE, id));
    }

    public void delete(UUID id) {
        if (!repository.deleteById(id)) {
            throw new ResourceNotFoundException(RESOURCE, id);
        }
    }
}
