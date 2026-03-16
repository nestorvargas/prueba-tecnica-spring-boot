package com.seguros.polizas.controller;

import com.seguros.polizas.dto.RiesgoRequest;
import com.seguros.polizas.model.EstadoPoliza;
import com.seguros.polizas.model.Poliza;
import com.seguros.polizas.model.Riesgo;
import com.seguros.polizas.model.TipoPoliza;
import com.seguros.polizas.service.PolizaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/polizas")
@RequiredArgsConstructor
public class PolizaController {

    private final PolizaService polizaService;

    @GetMapping
    public ResponseEntity<List<Poliza>> listar(
            @RequestParam(required = false) TipoPoliza tipo,
            @RequestParam(required = false) EstadoPoliza estado) {
        return ResponseEntity.ok(polizaService.listar(tipo, estado));
    }

    @GetMapping("/{id}/riesgos")
    public ResponseEntity<List<Riesgo>> getRiesgos(@PathVariable Long id) {
        return ResponseEntity.ok(polizaService.getRiesgos(id));
    }

    @PostMapping("/{id}/renovar")
    public ResponseEntity<Poliza> renovar(@PathVariable Long id) {
        return ResponseEntity.ok(polizaService.renovar(id));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Poliza> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(polizaService.cancelar(id));
    }

    @PostMapping("/{id}/riesgos")
    public ResponseEntity<Riesgo> agregarRiesgo(
            @PathVariable Long id,
            @RequestBody @Valid RiesgoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(polizaService.agregarRiesgo(id, request));
    }
}
