package com.reto.saucedemo.tasks;

import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.playwright.interactions.Click;

import java.util.List;

import static com.reto.saucedemo.userinterfaces.InventarioPage.BOTON_AGREGAR_PRODUCTO;

public class AgregarProductosAlCarrito {

    public static Performable llamados(List<String> productos) {
        Performable[] agregarCadaProducto = productos.stream()
                .map(producto -> Click.on(BOTON_AGREGAR_PRODUCTO.of(producto)))
                .toArray(Performable[]::new);

        return Task.where("{0} agrega al carrito los productos " + productos, agregarCadaProducto);
    }
}
