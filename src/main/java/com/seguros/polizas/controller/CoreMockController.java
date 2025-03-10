package com.seguros.polizas.controller;

import com.seguros.polizas.dto.CoreEventRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/core-mock")
public class CoreMockController {

    @PostMapping("/evento")
    public ResponseEntity<Map<String, String>> procesarEvento(@RequestBody @Valid CoreEventRequest request) {
        log.info("[CORE-MOCK] Evento recibido - tipo: {}, polizaId: {}", request.getEvento(), request.getPolizaId());
        log.info("[CORE-MOCK] Operación intentada hacia el sistema CORE transaccional legado");

        return ResponseEntity.ok(Map.of(
                "status", "OK",
                "message", "Evento registrado y enviado al CORE",
                "evento", request.getEvento(),
                "polizaId", String.valueOf(request.getPolizaId())
        ));
    }
}
