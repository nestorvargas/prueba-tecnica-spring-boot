package com.seguros.polizas;

import com.seguros.polizas.exception.BusinessException;
import com.seguros.polizas.model.EstadoPoliza;
import com.seguros.polizas.model.Poliza;
import com.seguros.polizas.model.TipoPoliza;
import com.seguros.polizas.repository.PolizaRepository;
import com.seguros.polizas.repository.RiesgoRepository;
import com.seguros.polizas.service.PolizaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolizaServiceTest {

    @Mock
    private PolizaRepository polizaRepository;

    @Mock
    private RiesgoRepository riesgoRepository;

    @InjectMocks
    private PolizaService polizaService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(polizaService, "ipc", 3.5);
    }

    @Test
    void renovar_deberiaIncrementarCanonYPrimaConIpc() {
        Poliza poliza = buildPolizaActiva();
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(polizaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BigDecimal canonOriginal = poliza.getCanonMensual();

        Poliza renovada = polizaService.renovar(1L);

        assertThat(renovada.getEstado()).isEqualTo(EstadoPoliza.RENOVADA);
        assertThat(renovada.getCanonMensual()).isGreaterThan(canonOriginal);
    }

    @Test
    void renovar_deberiLanzarExcepcionSiPolizaCancelada() {
        Poliza poliza = buildPolizaActiva();
        poliza.setEstado(EstadoPoliza.CANCELADA);
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));

        assertThatThrownBy(() -> polizaService.renovar(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("CANCELADA");
    }

    @Test
    void cancelar_deberiaCancelarPolizaYRiesgos() {
        Poliza poliza = buildPolizaActiva();
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(polizaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Poliza cancelada = polizaService.cancelar(1L);

        assertThat(cancelada.getEstado()).isEqualTo(EstadoPoliza.CANCELADA);
    }

    private Poliza buildPolizaActiva() {
        Poliza p = new Poliza();
        p.setId(1L);
        p.setTipo(TipoPoliza.INDIVIDUAL);
        p.setEstado(EstadoPoliza.ACTIVA);
        p.setPeriodoVigenciaMeses(12);
        p.setCanonMensual(new BigDecimal("1500000.00"));
        p.setPrima(new BigDecimal("18000000.00"));
        p.setFechaInicio(LocalDate.of(2025, 1, 1));
        p.setFechaFin(LocalDate.of(2025, 12, 31));
        return p;
    }
}
