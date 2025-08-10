package org.example.modelo;

import io.github.cdimascio.dotenv.Dotenv;

public enum cargos {
    MESTRE("CARGO_MESTRE"),
    NAO_PODE_VER_VIDA("CARGO_NAO_PODE_VER_VIDA"),
    PEW("CARGO_PEW"),
    HAL("CARGO_HAL");

    private final String id;

    cargos(String id){
        final Dotenv config = Dotenv.configure().load();
        this.id = config.get(id);}

    public String getId() {
        return id;
    }
}
