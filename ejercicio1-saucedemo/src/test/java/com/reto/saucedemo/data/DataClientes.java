package com.reto.saucedemo.data;

import com.reto.saucedemo.models.DatosCliente;
import net.datafaker.Faker;

import java.util.Locale;

import static com.reto.saucedemo.utils.constantes.ConstantesGenerales.IDIOMA_DATOS_PRUEBA;
import static com.reto.saucedemo.utils.constantes.ConstantesGenerales.LONGITUD_CODIGO_POSTAL;

public class DataClientes {

    private static final Faker FAKER = new Faker(Locale.of(IDIOMA_DATOS_PRUEBA));

    public static DatosCliente conDatosAleatorios() {
        return new DatosCliente(
                FAKER.name().firstName(),
                FAKER.name().lastName(),
                FAKER.number().digits(LONGITUD_CODIGO_POSTAL)
        );
    }
}
