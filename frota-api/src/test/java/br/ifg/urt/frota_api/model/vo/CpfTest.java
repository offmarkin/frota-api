package br.ifg.urt.frota_api.model.vo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CpfTest {

    @Test
    void aceitaCpfValidoComMascara() {
        Cpf cpf = new Cpf("529.982.247-25");
        assertEquals("52998224725", cpf.valor());
        assertEquals("529.982.247-25", cpf.formatado());
    }

    @Test
    void rejeitaDigitoVerificadorErrado() {
        assertThrows(IllegalArgumentException.class, () -> new Cpf("529.982.247-24"));
    }

    @Test
    void rejeitaDigitosRepetidos() {
        assertThrows(IllegalArgumentException.class, () -> new Cpf("111.111.111-11"));
    }
}
