package com.reto.saucedemo.userinterfaces;

import net.serenitybdd.screenplay.playwright.Target;

public class CarritoPage {

    public static final Target NOMBRES_PRODUCTOS = Target.the("nombres de productos en el carrito").locatedBy("[data-test='inventory-item-name']");
    public static final Target BOTON_CHECKOUT = Target.the("botón checkout").locatedBy("[data-test='checkout']");
}
