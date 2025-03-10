package com.seguros.polizas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoreEventRequest {

    @NotBlank(message = "El tipo de evento es obligatorio")
    private String evento;

    @NotNull(message = "El ID de póliza es obligatorio")
    private Long polizaId;
}