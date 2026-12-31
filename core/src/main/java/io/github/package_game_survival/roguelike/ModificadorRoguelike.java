package io.github.package_game_survival.roguelike;

import com.badlogic.gdx.graphics.g2d.Batch;
import io.github.package_game_survival.entidades.objetos.ObjetoConsumible;
import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;

/** Mejora obtenida durante una partida. Cada instancia guarda su propio estado. */
public abstract class ModificadorRoguelike {

    private final String id, nombre, descripcion;
    private final RarezaCarta rareza;
    private final int maxAcumulaciones;

    protected ModificadorRoguelike(String id, String nombre, String descripcion, RarezaCarta rareza, int maxAcumulaciones) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.rareza = rareza;
        this.maxAcumulaciones = maxAcumulaciones;
    }

    public void onApply(Jugador jugador) {}
    public void onAttack(Jugador jugador, float dirX, float dirY) {}
    public void onDash(Jugador jugador, float dirX, float dirY) {}
    public void onKill(Jugador jugador, Enemigo enemigo) {}
    /** @return el daño que finalmente recibe el jugador. */
    public int onTakeDamage(Jugador jugador, int danio) { return danio; }
    public void onParry(Jugador jugador) {}
    public void onGiroFuego(Jugador jugador) {}
    public void onEstocadaHit(Jugador jugador, Enemigo enemigo, boolean mato) {}
    /** Se llama antes de aplicar el consumible, por lo que puede alterar sus valores. */
    public void onConsumeItem(Jugador jugador, ObjetoConsumible item) {}
    public void onUpdate(Jugador jugador, float delta) {}
    public void onSleep(Jugador jugador) {}
    /** Dibujo opcional en coordenadas del mundo. */
    public void onDraw(Jugador jugador, Batch batch) {}
    /** false si la carta no debe sortearse (p. ej. requiere un movimiento del Santuario). */
    public boolean disponiblePara(Jugador jugador) { return true; }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public RarezaCarta getRareza() { return rareza; }
    public int getMaxAcumulaciones() { return maxAcumulaciones; }
}
