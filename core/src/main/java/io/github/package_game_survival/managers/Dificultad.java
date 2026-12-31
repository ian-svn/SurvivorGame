package io.github.package_game_survival.managers;

/** Parametros de una run. EXTREMO queda bloqueada hasta completar ambas sendas del Santuario. */
public enum Dificultad {
    FACIL("Facil", false),
    NORMAL("Normal", false),
    DIFICIL("Dificil", false),
    EXTREMO("Extremo", true);

    public final String etiqueta;
    public final boolean requiereDesbloqueo;

    Dificultad(String etiqueta, boolean requiereDesbloqueo) {
        this.etiqueta = etiqueta;
        this.requiereDesbloqueo = requiereDesbloqueo;
    }

    public static Dificultad parse(String raw) {
        if (raw == null) return NORMAL;
        if ("FINAL".equalsIgnoreCase(raw)) return EXTREMO;
        try { return valueOf(raw); } catch (Exception e) { return NORMAL; }
    }

    /** Texto de boton: nombre + multiplicador de Fragmentos de Luna. */
    public String etiquetaConMultiplicador() {
        return etiqueta + " (x" + textoMultiplicador() + ")";
    }

    public String textoMultiplicador() {
        float m = multFragmentos();
        if (m == (int) m) return String.valueOf((int) m);
        String t = String.format(java.util.Locale.US, "%.2f", m);
        if (t.endsWith("0")) t = t.substring(0, t.length() - 1);
        return t;
    }

    public int spdGuerrero() {
        return switch (this) {
            case FACIL -> 126;
            case NORMAL -> 118;
            case DIFICIL, EXTREMO -> 112;
        };
    }

    public float iframesGolpe() {
        return switch (this) {
            case FACIL -> 1.15f;
            case NORMAL -> 0.85f;
            case DIFICIL -> 0.65f;
            case EXTREMO -> 0.50f;
        };
    }

    public float parryVentana() {
        return switch (this) {
            case FACIL -> 0.28f;
            case NORMAL -> 0.24f;
            case DIFICIL -> 0.20f;
            case EXTREMO -> 0.18f;
        };
    }

    public float parryCdFallo() {
        return switch (this) {
            case FACIL -> 1.6f;
            case NORMAL -> 1.9f;
            case DIFICIL -> 2.3f;
            case EXTREMO -> 2.5f;
        };
    }

    public float parryCdAcierto() {
        return switch (this) {
            case FACIL -> 0.50f;
            case NORMAL -> 0.65f;
            case DIFICIL -> 0.85f;
            case EXTREMO -> 0.95f;
        };
    }

    public int lootDiurno() {
        return switch (this) {
            case FACIL -> 5;
            case NORMAL -> 4;
            case DIFICIL, EXTREMO -> 3;
        };
    }

    public float chancePocion() {
        return switch (this) {
            case FACIL -> 0.60f;
            case NORMAL -> 0.45f;
            case DIFICIL -> 0.30f;
            case EXTREMO -> 0.20f;
        };
    }

    /** Incremento de HP enemigo por noche superada (N = noches - 1). */
    public float hpPorNoche() {
        return switch (this) {
            case FACIL -> 0.15f;
            case NORMAL -> 0.25f;
            case DIFICIL -> 0.38f;
            case EXTREMO -> 0.50f;
        };
    }

    public int spdMeleeN1() {
        return switch (this) {
            case FACIL -> 48;
            case NORMAL -> 58;
            case DIFICIL -> 70;
            case EXTREMO -> 82;
        };
    }

    public int spdArqueroN1() {
        return switch (this) {
            case FACIL -> 62;
            case NORMAL -> 72;
            case DIFICIL -> 82;
            case EXTREMO -> 94;
        };
    }

    public int spdMagoN1() {
        return switch (this) {
            case FACIL -> 28;
            case NORMAL -> 36;
            case DIFICIL -> 46;
            case EXTREMO -> 56;
        };
    }

    /** noche 1-based. N2/N3/N4+ segun tabla. */
    public float chanceElite(int noche) {
        int idx = Math.max(0, Math.min(2, noche - 2));
        if (noche < 2) return 0f;
        return switch (this) {
            case FACIL -> new float[]{0f, 0.08f, 0.15f}[idx];
            case NORMAL -> new float[]{0.10f, 0.18f, 0.25f}[idx];
            case DIFICIL -> new float[]{0.20f, 0.32f, 0.45f}[idx];
            case EXTREMO -> new float[]{0.35f, 0.50f, 0.65f}[idx];
        };
    }

    public float multFragmentos() {
        return switch (this) {
            case FACIL -> 0.75f;
            case NORMAL -> 1f;
            case DIFICIL -> 1.45f;
            case EXTREMO -> 2f;
        };
    }

    public float multHpJefe() {
        return switch (this) {
            case FACIL -> 0.85f;
            case NORMAL -> 1f;
            case DIFICIL -> 1.20f;
            case EXTREMO -> 1.40f;
        };
    }

    /** Intervalo del Canal B del jefe. */
    public float intervaloCanalB(boolean fase2) {
        return switch (this) {
            case FACIL -> 8f;
            case NORMAL -> fase2 ? 3.8f : 5.5f;
            case DIFICIL, EXTREMO -> fase2 ? 2.7f : 4.2f;
        };
    }

    public boolean tensionAlta() { return this == DIFICIL || this == EXTREMO; }
    public boolean sinCuraSueltaDiurna() { return this == EXTREMO; }
    public float radioCalorHoguera() { return tensionAlta() ? 0.85f : 1f; }
    public boolean vanguardiaEspecial() { return this == DIFICIL || this == EXTREMO; }
}
