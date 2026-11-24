package cl.duoc.ferreteria.auth.util;

// Guía 18: dígito verificador del RUT (módulo 11), mismo algoritmo que validarRut del frontend
// (src/utils/validaciones.js). El formato lo revisa antes el @Pattern de los DTO.
public class RutValidador {

    private RutValidador() {
    }

    public static boolean esValido(String rut) {
        if (rut == null) {
            return false;
        }
        // Deja solo números y K: "12.345.678-5" -> "123456785"
        String limpio = rut.replaceAll("[^0-9kK]", "").toUpperCase();
        if (limpio.length() < 8 || limpio.length() > 9) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dvIngresado = limpio.charAt(limpio.length() - 1);
        if (!cuerpo.matches("\\d+")) {
            return false;
        }

        // Se recorre el cuerpo de derecha a izquierda multiplicando por 2, 3, 4, 5, 6, 7, 2, 3...
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char dvCalculado = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
        return dvCalculado == dvIngresado;
    }

    // Lo usan AuthService y UsuarioService: el GlobalExceptionHandler lo responde como 400 {error}
    public static void validar(String rut) {
        if (!esValido(rut)) {
            throw new IllegalArgumentException("rut: dígito verificador inválido");
        }
    }
}
