package com.reto.saucedemo.userinterfaces;

import net.serenitybdd.screenplay.playwright.Target;

public class CompraFinalizadaPage {

    public static final Target MENSAJE_CONFIRMACION = Target.the("mensaje de confirmación").locatedBy("[data-test='complete-header']");
}
