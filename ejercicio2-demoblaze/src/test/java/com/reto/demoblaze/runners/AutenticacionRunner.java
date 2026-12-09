package com.reto.demoblaze.runners;

import com.intuit.karate.junit5.Karate;

class AutenticacionRunner {

    @Karate.Test
    Karate ejecutarPruebasAutenticacion() {
        return Karate.run("classpath:features/autenticacion");
    }
}
