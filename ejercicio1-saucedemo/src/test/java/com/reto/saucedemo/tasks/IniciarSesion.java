package com.reto.saucedemo.tasks;

import com.reto.saucedemo.models.CredencialesUsuario;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.playwright.interactions.Click;
import net.serenitybdd.screenplay.playwright.interactions.Enter;
import net.serenitybdd.screenplay.playwright.interactions.Open;

import static com.reto.saucedemo.userinterfaces.InicioSesionPage.BOTON_INGRESAR;
import static com.reto.saucedemo.userinterfaces.InicioSesionPage.CAMPO_CLAVE;
import static com.reto.saucedemo.userinterfaces.InicioSesionPage.CAMPO_USUARIO;
import static com.reto.saucedemo.utils.LectorConfiguracion.obtenerVariable;
import static com.reto.saucedemo.utils.constantes.ConstantesVariablesEntorno.URL_BASE;

public class IniciarSesion {

    public static Performable con(CredencialesUsuario credenciales) {
        return Task.where("{0} inicia sesión con el usuario " + credenciales.usuario(),
                Open.url(obtenerVariable(URL_BASE)),
                Enter.theValue(credenciales.usuario()).into(CAMPO_USUARIO),
                Enter.theValue(credenciales.clave()).into(CAMPO_CLAVE),
                Click.on(BOTON_INGRESAR)
        );
    }
}
