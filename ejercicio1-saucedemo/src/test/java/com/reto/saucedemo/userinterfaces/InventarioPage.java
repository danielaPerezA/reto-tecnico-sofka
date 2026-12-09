package com.reto.saucedemo.userinterfaces;

import net.serenitybdd.screenplay.playwright.Target;

public class InventarioPage {

    public static final Target ICONO_CARRITO = Target.the("ícono del carrito").locatedBy("[data-test='shopping-cart-link']");
    public static final Target BOTON_AGREGAR_PRODUCTO = Target.the("botón agregar {0}")
            .locatedBy("[data-test='inventory-item']:has([data-test='inventory-item-name']:text-is('{0}')) button");
}
