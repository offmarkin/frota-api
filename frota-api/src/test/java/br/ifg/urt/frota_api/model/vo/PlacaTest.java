package br.ifg.urt.frota_api.model.vo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlacaTest {

    @Test
    void normalizaPlacaAntiga() {
        Placa placa = new Placa("abc-1234");
        assertEquals("ABC1234", placa.valor());
        assertEquals("ABC-1234", placa.formatada());
        assertFalse(placa.isMercosul());
    }

    @Test
    void aceitaPlacaMercosul() {
        Placa placa = new Placa("BRA2E19");
        assertTrue(placa.isMercosul());
        assertEquals("BRA2E19", placa.formatada());
    }

    @Test
    void rejeitaPlacaInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Placa("AB12345"));
        assertThrows(IllegalArgumentException.class, () -> new Placa(" "));
    }
}
