package com.reto.saucedemo.tasks;

import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.playwright.interactions.Click;

import static com.reto.saucedemo.userinterfaces.InventarioPage.ICONO_CARRITO;

public class AbrirCarritoCompras {

    public static Performable desdeElInventario() {
        return Task.where("{0} abre su carrito de compras", Click.on(ICONO_CARRITO));
    }
}
