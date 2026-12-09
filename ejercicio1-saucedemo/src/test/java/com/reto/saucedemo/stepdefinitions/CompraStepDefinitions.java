package com.reto.saucedemo.stepdefinitions;

import com.reto.saucedemo.data.DataClientes;
import com.reto.saucedemo.data.DataUsuarios;
import com.reto.saucedemo.questions.MensajeConfirmacionOrden;
import com.reto.saucedemo.questions.ProductosEnCarrito;
import com.reto.saucedemo.tasks.*;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.Actor;

import java.util.List;

import static com.reto.saucedemo.utils.constantes.ConstantesGenerales.PRODUCTOS_AGREGADOS;
import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static net.serenitybdd.screenplay.actors.OnStage.theActorInTheSpotlight;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsStringIgnoringCase;

public class CompraStepDefinitions {

    @Dado("que el cliente inicia sesión en la tienda como usuario {string}")
    public void elClienteIniciaSesion(String tipoUsuario) {
        theActorInTheSpotlight().attemptsTo(IniciarSesion.con(DataUsuarios.porTipo(tipoUsuario)));
    }

    @Cuando("agrega al carrito los siguientes productos")
    public void agregaProductosAlCarrito(List<String> productos) {
        Actor cliente = theActorInTheSpotlight();
        cliente.remember(PRODUCTOS_AGREGADOS, productos);
        cliente.attemptsTo(AgregarProductosAlCarrito.llamados(productos));
    }

    @Cuando("consulta su carrito de compras")
    public void consultaSuCarrito() {
        theActorInTheSpotlight().attemptsTo(AbrirCarritoCompras.desdeElInventario());
    }

    @Entonces("debería ver en el carrito los productos agregados")
    public void deberiaVerLosProductosAgregados() {
        Actor cliente = theActorInTheSpotlight();
        List<String> productosAgregados = cliente.recall(PRODUCTOS_AGREGADOS);

        cliente.should(seeThat("los productos del carrito", ProductosEnCarrito.listados(),
                containsInAnyOrder(productosAgregados.toArray(String[]::new))));
    }

    @Cuando("realiza la compra con sus datos de envío")
    public void realizaLaCompra() {
        theActorInTheSpotlight().attemptsTo(RealizarCompra.con(DataClientes.conDatosAleatorios()));
    }

    @Entonces("debería ver el mensaje de confirmación {string}")
    public void deberiaVerElMensajeDeConfirmacion(String mensajeEsperado) {
        theActorInTheSpotlight().should(seeThat("el mensaje de confirmación", MensajeConfirmacionOrden.mostrado(),
                containsStringIgnoringCase(mensajeEsperado)));
    }
}
