package com.reto.demoblaze.utils;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static com.reto.demoblaze.utils.constantes.ConstantesVariablesEntorno.RUTA_ARCHIVO_VARIABLES_ENTORNO;

public class LectorConfiguracion {

    private static final Properties VARIABLES_ARCHIVO = cargarArchivoVariables();

    public static String obtenerVariable(String nombreVariable) {
        String valor = System.getenv(nombreVariable);
        if (estaVacio(valor)) {
            valor = VARIABLES_ARCHIVO.getProperty(nombreVariable);
        }
        if (estaVacio(valor)) {
            throw new IllegalStateException(String.format(
                    "No se encontró la variable '%s'. Defínela como variable de entorno o en el archivo %s",
                    nombreVariable, RUTA_ARCHIVO_VARIABLES_ENTORNO));
        }
        return valor.trim();
    }

    private static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static Properties cargarArchivoVariables() {
        Properties propiedades = new Properties();
        Path rutaArchivo = Path.of(RUTA_ARCHIVO_VARIABLES_ENTORNO);
        if (Files.exists(rutaArchivo)) {
            try (Reader lector = Files.newBufferedReader(rutaArchivo, StandardCharsets.UTF_8)) {
                propiedades.load(lector);
            } catch (IOException e) {
                throw new UncheckedIOException("No fue posible leer el archivo " + rutaArchivo.toAbsolutePath(), e);
            }
        }
        return propiedades;
    }
}
