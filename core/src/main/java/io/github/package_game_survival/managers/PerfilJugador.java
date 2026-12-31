package io.github.package_game_survival.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.managers.Audio.AudioManager;

/** Meta-progresion persistente guardada en JSON local. */
public class PerfilJugador {

    public static final String ARCHIVO = "fellmoon_beta_save.json";
    public static final int NODOS_CADENA = 4;

    public static final int FRAGMENTOS_POR_DIA = 10;
    public static final int FRAGMENTOS_POR_KILL = 1;
    public static final int BONUS_JEFE = 100;

    /** ~1 run Normal (~190). Facil (~142) cubre ~2/3 de cada buff. El 4to tambien otorga el movimiento. */
    private static final int[] COSTOS_A = {210, 210, 210, 210};
    private static final int[] COSTOS_B = {210, 210, 210, 210};
    private static PerfilJugador instancia;

    public int fragmentosLuna;
    public int runsCompletadas;
    public int mejorDiaAlcanzado;
    public int enemigosEliminadosTotales;

    /** 0..4 nodos comprados de cada cadena (4 = movimiento desbloqueado). */
    public int nodosCadenaA;
    public int nodosCadenaB;
    public String ultimaDificultad = Dificultad.NORMAL.name();
    public boolean finalDesbloqueada;
    public float volumenMusica = 0.25f;
    public float volumenEfectos = 0.80f;

    public PerfilJugador() {}

    public static PerfilJugador get() {
        if (instancia == null) instancia = cargar();
        return instancia;
    }

    private static Json crearJson() {
        Json json = new Json(JsonWriter.OutputType.json);
        json.setIgnoreUnknownFields(true);
        json.setUsePrototypes(false);
        return json;
    }

    private static PerfilJugador cargar() {
        PerfilJugador perfil = null;
        try {
            FileHandle f = Gdx.files.local(ARCHIVO);
            if (f.exists()) perfil = crearJson().fromJson(PerfilJugador.class, f);
        } catch (Exception e) {
            Gdx.app.log("Perfil", "WARNING: guardado ilegible, se crea uno nuevo: " + e.getMessage());
        }
        if (perfil == null) perfil = new PerfilJugador();
        perfil.sanear();
        perfil.aplicarAudio();
        return perfil;
    }

    private void sanear() {
        fragmentosLuna = Math.max(0, fragmentosLuna);
        runsCompletadas = Math.max(0, runsCompletadas);
        mejorDiaAlcanzado = Math.max(0, mejorDiaAlcanzado);
        enemigosEliminadosTotales = Math.max(0, enemigosEliminadosTotales);
        nodosCadenaA = MathUtils.clamp(nodosCadenaA, 0, NODOS_CADENA);
        nodosCadenaB = MathUtils.clamp(nodosCadenaB, 0, NODOS_CADENA);
        if (ultimaDificultad == null || ultimaDificultad.isEmpty()) ultimaDificultad = Dificultad.NORMAL.name();
        if (santuarioCompleto()) finalDesbloqueada = true;
        Dificultad d = Dificultad.parse(ultimaDificultad);
        if (d == Dificultad.EXTREMO && !finalDesbloqueada) ultimaDificultad = Dificultad.NORMAL.name();
        volumenMusica = MathUtils.clamp(volumenMusica, 0f, 1f);
        volumenEfectos = MathUtils.clamp(volumenEfectos, 0f, 1f);
    }

    public void aplicarAudio() {
        AudioManager.getControler().setVolumenMusica(volumenMusica);
        AudioManager.getControler().setVolumenEfectos(volumenEfectos);
    }

    public void setVolumenMusica(float v) {
        volumenMusica = MathUtils.clamp(v, 0f, 1f);
        AudioManager.getControler().setVolumenMusica(volumenMusica);
    }

    public void setVolumenEfectos(float v) {
        volumenEfectos = MathUtils.clamp(v, 0f, 1f);
        AudioManager.getControler().setVolumenEfectos(volumenEfectos);
    }

    public void guardar() {
        sanear();
        try {
            Gdx.files.local(ARCHIVO).writeString(crearJson().prettyPrint(this), false, "UTF-8");
        } catch (Exception e) {
            Gdx.app.log("Perfil", "WARNING: no se pudo guardar el perfil: " + e.getMessage());
        }
    }

    public Dificultad getUltimaDificultad() { return Dificultad.parse(ultimaDificultad); }

    public void setUltimaDificultad(Dificultad d) {
        if (d == Dificultad.EXTREMO && !finalDesbloqueada) d = Dificultad.NORMAL;
        ultimaDificultad = d.name();
        guardar();
    }

    public boolean santuarioCompleto() {
        return nodosCadenaA >= NODOS_CADENA && nodosCadenaB >= NODOS_CADENA;
    }

    /** Atajo de debug: completa ambas sendas y desbloquea Extremo. */
    public boolean completarSendas() {
        if (santuarioCompleto()) return false;
        nodosCadenaA = NODOS_CADENA;
        nodosCadenaB = NODOS_CADENA;
        finalDesbloqueada = true;
        guardar();
        return true;
    }

    public static int calcularFragmentos(int diasSobrevividos, int kills, boolean jefeDerrotado) {
        return diasSobrevividos * FRAGMENTOS_POR_DIA + kills * FRAGMENTOS_POR_KILL + (jefeDerrotado ? BONUS_JEFE : 0);
    }

    public int registrarFinDeRun(boolean victoria, int diaAlcanzado, int diasSobrevividos, int kills) {
        int base = calcularFragmentos(diasSobrevividos, kills, victoria);
        int ganados = Math.round(base * getUltimaDificultad().multFragmentos());
        fragmentosLuna += ganados;
        if (victoria) runsCompletadas++;
        mejorDiaAlcanzado = Math.max(mejorDiaAlcanzado, diaAlcanzado);
        enemigosEliminadosTotales += kills;
        guardar();
        return ganados;
    }

    public static int costoNodoA(int nodos) {
        return nodos < 0 || nodos >= COSTOS_A.length ? -1 : COSTOS_A[nodos];
    }

    public static int costoNodoB(int nodos) {
        return nodos < 0 || nodos >= COSTOS_B.length ? -1 : COSTOS_B[nodos];
    }

    public boolean comprarNodoA() {
        int costo = costoNodoA(nodosCadenaA);
        if (costo < 0 || fragmentosLuna < costo) return false;
        fragmentosLuna -= costo;
        nodosCadenaA++;
        if (santuarioCompleto()) finalDesbloqueada = true;
        guardar();
        return true;
    }

    public boolean comprarNodoB() {
        int costo = costoNodoB(nodosCadenaB);
        if (costo < 0 || fragmentosLuna < costo) return false;
        fragmentosLuna -= costo;
        nodosCadenaB++;
        if (santuarioCompleto()) finalDesbloqueada = true;
        guardar();
        return true;
    }

    public void aplicarMejoras(Jugador jugador) {
        if (nodosCadenaA >= 1) {
            jugador.alterarDanio(3);
            jugador.aumentarRadioCalor(25f);
        }
        if (nodosCadenaA >= 2) {
            jugador.alterarVelocidad(6);
            jugador.escalarCooldownDash(0.9f);
        }
        if (nodosCadenaA >= 3) jugador.setDashDejaFuego(true);
        if (nodosCadenaA >= 4) {
            jugador.aumentarVidaMaxima(8);
            jugador.setGiroFuegoDesbloqueado(true);
        }

        if (nodosCadenaB >= 1) {
            jugador.sumarBonoDanio(0.06f);
            jugador.mejorarRangoAtaque(6f, 0f);
        }
        if (nodosCadenaB >= 2) jugador.setReduccionGuardia(0.06f);
        if (nodosCadenaB >= 3) jugador.setFocoLetal(true);
        if (nodosCadenaB >= 4) {
            jugador.aumentarVidaMaxima(8);
            jugador.setEstocadaDesbloqueada(true);
        }
    }
}
