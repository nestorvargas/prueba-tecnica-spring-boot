package com.seguros.polizas.service;

import com.seguros.polizas.exception.BusinessException;
import com.seguros.polizas.model.EstadoRiesgo;
import com.seguros.polizas.model.Riesgo;
import com.seguros.polizas.repository.RiesgoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiesgoService {

    private final RiesgoRepository riesgoRepository;

    @Transactional
    public Riesgo cancelar(Long riesgoId) {
        Riesgo riesgo = riesgoRepository.findById(riesgoId)
                .orElseThrow(() -> new EntityNotFoundException("Riesgo no encontrado con id: " + riesgoId));

        if (riesgo.getEstado() == EstadoRiesgo.CANCELADO) {
            throw new BusinessException("El riesgo ya se encuentra cancelado");
        }

        riesgo.setEstado(EstadoRiesgo.CANCELADO);
        log.info("Riesgo {} cancelado de póliza {}", riesgoId, riesgo.getPoliza().getId());
        return riesgoRepository.save(riesgo);
    }
}