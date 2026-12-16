package com.health.healthsem.discharge;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/**
 * Implementacion en memoria, valida para arrancar y para pruebas.
 * Ordena por fecha de creacion descendente y, a igualdad de fecha, por id.
 * Queda inactiva cuando se activa el perfil {@code fhir}, que registra
 * {@link com.health.healthsem.discharge.fhir.FhirDischargeReportRepository}.
 */
@Repository
@Profile("!fhir")
public class InMemoryDischargeReportRepository implements DischargeReportRepository {

    private static final Comparator<DischargeReport> BY_CREATED_AT_DESC =
            Comparator.comparing(DischargeReport::createdAt).reversed()
                    .thenComparing(DischargeReport::id);

    private final Map<UUID, DischargeReport> store = new ConcurrentHashMap<>();

    @Override
    public DischargeReport save(DischargeReport report) {
        store.put(report.id(), report);
        return report;
    }

    @Override
    public Optional<DischargeReport> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<DischargeReport> findAll() {
        return store.values().stream()
                .sorted(BY_CREATED_AT_DESC)
                .toList();
    }

    @Override
    public Optional<DischargeReport> update(UUID id, UnaryOperator<DischargeReport> updater) {
        return Optional.ofNullable(store.computeIfPresent(id, (key, current) -> updater.apply(current)));
    }

    @Override
    public boolean deleteById(UUID id) {
        return store.remove(id) != null;
    }
}
