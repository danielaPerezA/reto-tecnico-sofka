package com.reto.saucedemo.data;

import com.reto.saucedemo.models.CredencialesUsuario;

import java.util.Locale;

import static com.reto.saucedemo.utils.LectorConfiguracion.obtenerVariable;
import static com.reto.saucedemo.utils.constantes.ConstantesVariablesEntorno.CLAVE_USUARIOS;
import static com.reto.saucedemo.utils.constantes.ConstantesVariablesEntorno.USUARIO_ESTANDAR;

public class DataUsuarios {

    public static CredencialesUsuario paraElUsuarioEstandar() {
        return new CredencialesUsuario(obtenerVariable(USUARIO_ESTANDAR), obtenerVariable(CLAVE_USUARIOS));
    }

    public static CredencialesUsuario porTipo(String tipoUsuario) {
        return switch (tipoUsuario.trim().toLowerCase(Locale.ROOT)) {
            case "estandar" -> paraElUsuarioEstandar();
            default -> throw new IllegalArgumentException("Tipo de usuario no soportado: '" + tipoUsuario + "'");
        };
    }
}
