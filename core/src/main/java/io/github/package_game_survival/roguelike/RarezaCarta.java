package io.github.package_game_survival.roguelike;

import com.badlogic.gdx.graphics.Color;

public enum RarezaCarta {
    COMUN("COMUN", 50, 0.75f, 0.78f, 0.8f),
    RARA("RARA", 30, 0.3f, 0.6f, 1f),
    EPICA("EPICA", 15, 0.75f, 0.4f, 1f),
    LUNAR("LUNAR", 7, 1f, 0.85f, 0.4f);

    public final String nombre;
    public final int peso;
    public final Color color;

    RarezaCarta(String nombre, int peso, float r, float g, float b) {
        this.nombre = nombre;
        this.peso = peso;
        this.color = new Color(r, g, b, 1f);
    }
}
