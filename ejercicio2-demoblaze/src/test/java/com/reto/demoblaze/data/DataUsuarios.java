package com.reto.demoblaze.data;

import net.datafaker.Faker;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;

import static com.reto.demoblaze.utils.constantes.ConstantesGenerales.IDIOMA_DATOS_PRUEBA;
import static com.reto.demoblaze.utils.constantes.ConstantesGenerales.LONGITUD_MAXIMA_CLAVE;
import static com.reto.demoblaze.utils.constantes.ConstantesGenerales.LONGITUD_MINIMA_CLAVE;
import static com.reto.demoblaze.utils.constantes.ConstantesGenerales.PREFIJO_USUARIO;

public class DataUsuarios {

    private static final Faker FAKER = new Faker(Locale.of(IDIOMA_DATOS_PRUEBA));

    /** Usuario único en cada llamada: prefijo + nombre aleatorio + marca de tiempo. */
    public static Map<String, String> usuarioNuevo() {
        String usuario = PREFIJO_USUARIO
                + FAKER.name().firstName().toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "")
                + "_" + System.currentTimeMillis();
        return Map.of("usuario", usuario, "clave", claveAleatoria());
    }

    public static String claveAleatoria() {
        return FAKER.internet().password(LONGITUD_MINIMA_CLAVE, LONGITUD_MAXIMA_CLAVE);
    }

    /** El front de demoblaze envía la clave codificada en Base64; los servicios esperan el mismo formato. */
    public static String codificarClave(String clave) {
        return Base64.getEncoder().encodeToString(clave.getBytes(StandardCharsets.UTF_8));
    }
}
