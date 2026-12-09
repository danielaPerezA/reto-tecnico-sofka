package com.reto.saucedemo.questions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.playwright.abilities.BrowseTheWebWithPlaywright;

import static com.reto.saucedemo.userinterfaces.CompraFinalizadaPage.MENSAJE_CONFIRMACION;

public class MensajeConfirmacionOrden implements Question<String> {

    public static MensajeConfirmacionOrden mostrado() {
        return new MensajeConfirmacionOrden();
    }

    @Override
    public String answeredBy(Actor actor) {
        return BrowseTheWebWithPlaywright.as(actor).getCurrentPage()
                .locator(MENSAJE_CONFIRMACION.asSelector())
                .textContent()
                .trim();
    }
}
