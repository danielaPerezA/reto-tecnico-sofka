package com.reto.saucedemo.stepdefinitions.hooks;

import com.microsoft.playwright.BrowserType;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.playwright.actors.PlaywrightCast;

import java.util.Locale;

import static com.reto.saucedemo.utils.LectorConfiguracion.obtenerVariable;
import static com.reto.saucedemo.utils.constantes.ConstantesGenerales.NAVEGADORES_PLAYWRIGHT;
import static com.reto.saucedemo.utils.constantes.ConstantesGenerales.NOMBRE_ACTOR;
import static com.reto.saucedemo.utils.constantes.ConstantesVariablesEntorno.HEADLESS_MODE;
import static com.reto.saucedemo.utils.constantes.ConstantesVariablesEntorno.NAVEGADOR;

public class ConfiguracionEscenarioHooks {

    @Before(order = 0)
    public void prepararEscenario() {
        String navegador = obtenerVariable(NAVEGADOR).toLowerCase(Locale.ROOT);
        if (!NAVEGADORES_PLAYWRIGHT.contains(navegador)) {
            throw new IllegalArgumentException("Navegador no soportado por Playwright: '" + navegador
                    + "'. Valores permitidos: " + NAVEGADORES_PLAYWRIGHT);
        }
        boolean modoHeadless = Boolean.parseBoolean(obtenerVariable(HEADLESS_MODE));

        OnStage.setTheStage(new PlaywrightCast()
                .withLaunchOptions(new BrowserType.LaunchOptions().setHeadless(modoHeadless))
                .withBrowserType(navegador));
        OnStage.theActorCalled(NOMBRE_ACTOR);
    }

    @After
    public void finalizarEscenario() {
        OnStage.drawTheCurtain();
    }
}
