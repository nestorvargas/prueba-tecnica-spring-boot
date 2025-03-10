package com.seguros.polizas.service;

import com.seguros.polizas.dto.RiesgoRequest;
import com.seguros.polizas.exception.BusinessException;
import com.seguros.polizas.model.*;
import com.seguros.polizas.repository.PolizaRepository;
import com.seguros.polizas.repository.RiesgoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PolizaService {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;

    @Value("${poliza.ipc:3.5}")
    private double ipc;

    public List<Poliza> listar(TipoPoliza tipo, EstadoPoliza estado) {
        if (tipo != null && estado != null) {
            return polizaRepository.findByTipoAndEstado(tipo, estado);
        } else if (tipo != null) {
            return polizaRepository.findByTipo(tipo);
        } else if (estado != null) {
            return polizaRepository.findByEstado(estado);
        }
        return polizaRepository.findAll();
    }

    public List<Riesgo> getRiesgos(Long polizaId) {
        findPolizaOrThrow(polizaId);
        return riesgoRepository.findByPolizaId(polizaId);
    }

    @Transactional
    public Poliza renovar(Long polizaId) {
        Poliza poliza = findPolizaOrThrow(polizaId);

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("No se puede renovar una póliza en estado CANCELADA");
        }

        BigDecimal factorIpc = BigDecimal.ONE.add(
                BigDecimal.valueOf(ipc / 100).setScale(4, RoundingMode.HALF_UP)
        );

        BigDecimal nuevoCanon = poliza.getCanonMensual()
                .multiply(factorIpc)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal nuevaPrima = nuevoCanon
                .multiply(BigDecimal.valueOf(poliza.getPeriodoVigenciaMeses()))
                .setScale(2, RoundingMode.HALF_UP);

        poliza.setCanonMensual(nuevoCanon);
        poliza.setPrima(nuevaPrima);
        poliza.setEstado(EstadoPoliza.RENOVADA);
        poliza.setFechaInicio(poliza.getFechaFin().plusDays(1));
        poliza.setFechaFin(poliza.getFechaInicio().plusMonths(poliza.getPeriodoVigenciaMeses()));

        log.info("Póliza {} renovada. Nuevo canon: {}, Nueva prima: {}", polizaId, nuevoCanon, nuevaPrima);
        return polizaRepository.save(poliza);
    }

    @Transactional
    public Poliza cancelar(Long polizaId) {
        Poliza poliza = findPolizaOrThrow(polizaId);

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("La póliza ya se encuentra cancelada");
        }

        poliza.setEstado(EstadoPoliza.CANCELADA);
        poliza.getRiesgos().forEach(r -> r.setEstado(EstadoRiesgo.CANCELADO));

        log.info("Póliza {} cancelada junto con {} riesgo(s)", polizaId, poliza.getRiesgos().size());
        return polizaRepository.save(poliza);
    }

    @Transactional
    public Riesgo agregarRiesgo(Long polizaId, RiesgoRequest request) {
        Poliza poliza = findPolizaOrThrow(polizaId);

        if (poliza.getTipo() != TipoPoliza.COLECTIVA) {
            throw new BusinessException("Solo se pueden agregar riesgos a pólizas de tipo COLECTIVA");
        }

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("No se pueden agregar riesgos a una póliza cancelada");
        }

        Riesgo riesgo = new Riesgo();
        riesgo.setPoliza(poliza);
        riesgo.setDescripcion(request.getDescripcion());
        riesgo.setValorAsegurado(request.getValorAsegurado());
        riesgo.setEstado(EstadoRiesgo.ACTIVO);

        log.info("Riesgo agregado a póliza colectiva {}", polizaId);
        return riesgoRepository.save(riesgo);
    }

    private Poliza findPolizaOrThrow(Long id) {
        return polizaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Póliza no encontrada con id: " + id));
    }
}