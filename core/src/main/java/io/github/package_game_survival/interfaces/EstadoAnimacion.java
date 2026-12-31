package io.github.package_game_survival.interfaces;

public enum EstadoAnimacion {
    IDLE_UP, IDLE_DOWN, IDLE_LEFT, IDLE_RIGHT,
    IDLE_DIAG_UP_RIGHT, IDLE_DIAG_UP_LEFT,
    WALK_UP, WALK_DOWN, WALK_LEFT, WALK_RIGHT,
    WALK_DIAG_UP_RIGHT, WALK_DIAG_UP_LEFT,
    // Opcionales: si el atlas no trae estas regiones se mantiene el sprite actual.
    ATTACK, DASH, PARRY, DEATH;

    public boolean esAccion() {
        return this == ATTACK || this == DASH || this == PARRY || this == DEATH;
    }
}
