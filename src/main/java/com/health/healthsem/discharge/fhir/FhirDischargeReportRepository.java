package com.health.healthsem.discharge.fhir;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

import ca.uhn.fhir.context.FhirContext;
import org.hl7.fhir.r5.model.Bundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.health.healthsem.discharge.DischargeReport;
import com.health.healthsem.discharge.DischargeReportRepository;

/**
 * Implementacion FHIR R5 del repositorio de informes de alta, en construccion.
 *
 * <p>{@link #save(DischargeReport)} mapea el informe a un Bundle FHIR R5 y lo
 * envia al servidor configurado en {@code app.fhir.server-url}. El resto de
 * operaciones no tienen logica todavia y devuelven valores vacios. Se activa
 * con el perfil {@code fhir}; en ese perfil la API aun no puede listar ni
 * consultar informes.
 */
@Repository
@Profile("fhir")
public class FhirDischargeReportRepository implements DischargeReportRepository {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(FhirDischargeReportRepository.class);
    private static final FhirContext FHIR_CONTEXT = FhirContext.forR5();

    private final FhirServerClient fhirServerClient;

    public FhirDischargeReportRepository(FhirServerClient fhirServerClient) {
        this.fhirServerClient = fhirServerClient;
    }

    @Override
    public DischargeReport save(DischargeReport report) {
        Bundle bundle = FhirBundleMapper.toBundle(report);
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Bundle FHIR generado:\n{}",
                    FHIR_CONTEXT.newJsonParser()
                            .setPrettyPrint(true)
                            .encodeResourceToString(bundle));
        }
        fhirServerClient.send(bundle);
        return report;
    }

    @Override
    public Optional<DischargeReport> findById(UUID id) {
        return null;
    }

    @Override
    public List<DischargeReport> findAll() {
        return null;
    }

    @Override
    public Optional<DischargeReport> update(UUID id, UnaryOperator<DischargeReport> updater) {
        return null;
    }

    @Override
    public boolean deleteById(UUID id) {
        return false;
    }
}
