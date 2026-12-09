package com.reto.saucedemo.questions;

import com.microsoft.playwright.Locator;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.playwright.abilities.BrowseTheWebWithPlaywright;

import java.util.List;

import static com.reto.saucedemo.userinterfaces.CarritoPage.NOMBRES_PRODUCTOS;

public class ProductosEnCarrito implements Question<List<String>> {

    public static ProductosEnCarrito listados() {
        return new ProductosEnCarrito();
    }

    @Override
    public List<String> answeredBy(Actor actor) {
        Locator nombresProductos = BrowseTheWebWithPlaywright.as(actor).getCurrentPage()
                .locator(NOMBRES_PRODUCTOS.asSelector());
        nombresProductos.first().waitFor();
        return nombresProductos.allTextContents().stream().map(String::trim).toList();
    }
}
