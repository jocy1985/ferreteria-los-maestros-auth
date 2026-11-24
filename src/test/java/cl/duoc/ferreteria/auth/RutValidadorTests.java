package cl.duoc.ferreteria.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import cl.duoc.ferreteria.auth.util.RutValidador;

// Prueba unitaria simple (no levanta Spring ni usa la base): solo el algoritmo módulo 11
class RutValidadorTests {

    @Test
    void aceptaRutValidosConYSinPuntos() {
        assertTrue(RutValidador.esValido("12.345.678-5"));
        assertTrue(RutValidador.esValido("12345678-5"));
        assertTrue(RutValidador.esValido("123456785"));
        assertTrue(RutValidador.esValido("9.876.543-3"));
    }

    @Test
    void aceptaDigitoKYCero() {
        assertTrue(RutValidador.esValido("10.000.013-K"));
        assertTrue(RutValidador.esValido("10.000.013-k"));
        assertTrue(RutValidador.esValido("10.000.004-0"));
    }

    @Test
    void rechazaDigitoIncorrecto() {
        assertFalse(RutValidador.esValido("12.345.678-9"));
        assertFalse(RutValidador.esValido("10.000.013-0"));
        assertFalse(RutValidador.esValido("11.111.111-K"));
    }

    @Test
    void rechazaValoresSinSentido() {
        assertFalse(RutValidador.esValido(null));
        assertFalse(RutValidador.esValido("string"));
        assertFalse(RutValidador.esValido("1-9"));
    }
}
