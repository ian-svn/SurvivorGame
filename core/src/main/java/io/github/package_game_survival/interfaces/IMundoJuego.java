package io.github.package_game_survival.interfaces;

import io.github.package_game_survival.entidades.efectos.EfectoProcedural;
import io.github.package_game_survival.entidades.efectos.Proyectil;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.efectos.TextoFlotante;
import io.github.package_game_survival.algoritmos.FlowField;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;
import io.github.package_game_survival.entidades.bloques.Bloque;
import io.github.package_game_survival.entidades.objetos.Objeto;
import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.managers.GestorTiempo;

public interface IMundoJuego {
    void agregarActor(Actor actor);

    Array<Enemigo> getEnemigos();
    Array<Objeto> getObjetos();
    boolean colisionaConSolido(Rectangle rect);
    FlowField getFlowField();

    void triggerShake(float intensidad, float duracion);
    void triggerHitstop(float duracion);
    /** Hitstop extendido, reservado para momentos clave como la muerte del jefe. */
    void triggerHitstopEpico(float duracion);
    Vector2 getOffsetShake();

    /** Entrega un proyectil activo del pool; el llamador debe inicializarlo con init(). */
    Proyectil crearProyectil();
    Array<Proyectil> getProyectiles();
    void crearEfecto(EfectoProcedural.Forma forma, float x, float y, float radio, float duracion, Color color);
    void crearRayo(float x1, float y1, float x2, float y2, Color color);

    void crearOrbeExperiencia(float x, float y, int valor);
    void crearZonaFuego(float x, float y, float radio, float duracion, int danio);
    void crearBaldosaHielo(float x, float y, float radio, float duracion, float slow);
    void evaporarCharcosEn(float x, float y, float radio);
    void apagarCalorHoguera(float segundos);
    boolean hogueraCalorActivo();
    float hogueraX();
    float hogueraY();

    void mostrarTexto(CharSequence texto, float x, float y, TextoFlotante.Tipo tipo);
    void mostrarNumero(int valor, float x, float y, TextoFlotante.Tipo tipo);
    Array<Bloque> getBloques();

    Jugador getJugador();
    GestorTiempo getGestorTiempo();
    Stage getStageMundo();

    float getAncho();
    float getAlto();
}
