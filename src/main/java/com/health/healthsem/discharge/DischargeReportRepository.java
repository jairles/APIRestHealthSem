package com.health.healthsem.discharge;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * Puerto de persistencia de informes de alta. Mantenerlo como interfaz
 * permite sustituir la implementacion en memoria por JPA sin tocar el
 * servicio ni el contrato HTTP.
 */
public interface DischargeReportRepository {

    DischargeReport save(DischargeReport report);

    Optional<DischargeReport> findById(UUID id);

    List<DischargeReport> findAll();

    Optional<DischargeReport> update(UUID id, UnaryOperator<DischargeReport> updater);

    boolean deleteById(UUID id);
}
