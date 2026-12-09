package com.reto.saucedemo.tasks;

import com.reto.saucedemo.models.DatosCliente;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.playwright.interactions.Click;
import net.serenitybdd.screenplay.playwright.interactions.Enter;

import static com.reto.saucedemo.userinterfaces.CarritoPage.BOTON_CHECKOUT;
import static com.reto.saucedemo.userinterfaces.InformacionClientePage.BOTON_CONTINUAR;
import static com.reto.saucedemo.userinterfaces.InformacionClientePage.CAMPO_APELLIDO;
import static com.reto.saucedemo.userinterfaces.InformacionClientePage.CAMPO_CODIGO_POSTAL;
import static com.reto.saucedemo.userinterfaces.InformacionClientePage.CAMPO_NOMBRE;
import static com.reto.saucedemo.userinterfaces.ResumenCompraPage.BOTON_FINALIZAR;

public class RealizarCompra {

    public static Performable con(DatosCliente datosCliente) {
        return Task.where("{0} realiza la compra con sus datos de envío",
                Click.on(BOTON_CHECKOUT),
                Enter.theValue(datosCliente.nombre()).into(CAMPO_NOMBRE),
                Enter.theValue(datosCliente.apellido()).into(CAMPO_APELLIDO),
                Enter.theValue(datosCliente.codigoPostal()).into(CAMPO_CODIGO_POSTAL),
                Click.on(BOTON_CONTINUAR),
                Click.on(BOTON_FINALIZAR)
        );
    }
}
