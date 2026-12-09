package com.reto.saucedemo.models;

public record CredencialesUsuario(String usuario, String clave) {

    @Override
    public String toString() {
        return "CredencialesUsuario[usuario=" + usuario + ", clave=****]";
    }
}
