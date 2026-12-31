package io.github.package_game_survival.managers;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import io.github.package_game_survival.interfaces.EstadoAnimacion;

public class GestorAnimacion {

    private static final EstadoAnimacion[] ACCIONES = {
        EstadoAnimacion.ATTACK, EstadoAnimacion.DASH, EstadoAnimacion.PARRY, EstadoAnimacion.DEATH
    };

    private final boolean isStatic;
    private TextureRegion staticRegion;

    private ObjectMap<EstadoAnimacion, Animation<TextureRegion>> animations;
    private ObjectMap<EstadoAnimacion, TextureRegion> staticFrames;

    private EstadoAnimacion currentEstado = null;
    private float EstadoTime = 0f;
    private EstadoAnimacion defaultEstado = null;
    private TextureRegion frameRespaldo;

    // Acción opcional superpuesta al movimiento (ATTACK, DASH, PARRY, DEATH).
    private EstadoAnimacion accion = null;
    private float tiempoAccion = 0f;
    private float duracionAccion = 0f;

    public GestorAnimacion(TextureRegion staticRegion) {
        this.isStatic = true;
        this.staticRegion = staticRegion;
    }

    public GestorAnimacion() {
        this.isStatic = false;
        this.animations = new ObjectMap<>();
        this.staticFrames = new ObjectMap<>();
    }

    public void agregarAnimacion(EstadoAnimacion estado, Animation<TextureRegion> animacion) {
        if (isStatic) return;
        animations.put(estado, animacion);
    }

    public void agregarFrameEstatico(EstadoAnimacion estado, TextureRegion frame) {
        if (isStatic || frame == null) return;
        staticFrames.put(estado, frame);
    }

    public boolean tieneEstado(EstadoAnimacion estado) {
        return !isStatic && estado != null && (animations.containsKey(estado) || staticFrames.containsKey(estado));
    }

    public void setDefaultEstado(EstadoAnimacion estado) {
        if (isStatic) return;
        this.defaultEstado = estado;
        if (this.currentEstado == null) {
            setEstado(defaultEstado);
        }
    }

    public void setEstado(EstadoAnimacion estado) {
        if (isStatic || (estado == currentEstado)) return;

        if (estado != null && estado.esAccion()) {
            reproducirAccion(estado, 0f);
            return;
        }
        this.currentEstado = (estado == null) ? defaultEstado : estado;

        if (currentEstado != null && animations.containsKey(currentEstado)) {
            EstadoTime = 0f;
        }
    }

    /**
     * Reproduce una acción opcional. Si el atlas no la incluye no hace nada y se sigue viendo el sprite actual.
     * @param duracion segundos; <= 0 usa la duración de la animación.
     */
    public boolean reproducirAccion(EstadoAnimacion estado, float duracion) {
        if (!tieneEstado(estado)) return false;
        Animation<TextureRegion> anim = animations.get(estado);
        accion = estado;
        tiempoAccion = 0f;
        duracionAccion = duracion > 0f ? duracion : (anim != null ? anim.getAnimationDuration() : 0.2f);
        return true;
    }

    public float getDuracionAccion() { return duracionAccion; }

    public void update(float delta) {
        if (isStatic) return;
        EstadoTime += delta;
        if (accion != null) {
            tiempoAccion += delta;
            if (tiempoAccion >= duracionAccion && accion != EstadoAnimacion.DEATH) accion = null;
        }
    }

    public TextureRegion getFrame() {
        if (isStatic) return staticRegion;
        if (accion != null) {
            Animation<TextureRegion> anim = animations.get(accion);
            if (anim != null) return anim.getKeyFrame(tiempoAccion, false);
            return staticFrames.get(accion);
        }
        if (currentEstado == null) return frameRespaldo;

        Animation<TextureRegion> anim = animations.get(currentEstado);
        if (anim != null) return anim.getKeyFrame(EstadoTime, true);

        TextureRegion staticFrame = staticFrames.get(currentEstado);
        return staticFrame != null ? staticFrame : frameRespaldo;
    }

    public void inicializarAtlas(TextureAtlas atlas) {
        animations.clear();
        staticFrames.clear();
        accion = null;
        frameRespaldo = atlas.findRegion("abajoIdle");
        if (frameRespaldo == null && atlas.getRegions().notEmpty()) frameRespaldo = atlas.getRegions().first();

        Array<TextureRegion> right = buscar(atlas, "Der1", "der2", "der3");
        agregarLoop(EstadoAnimacion.WALK_RIGHT, right);
        agregarLoop(EstadoAnimacion.WALK_LEFT, espejar(right));

        Array<TextureRegion> up = buscar(atlas, "arriba", "arriba1");
        agregarLoop(EstadoAnimacion.WALK_UP, up);
        agregarLoop(EstadoAnimacion.WALK_DOWN, buscar(atlas, "abajo1", "abajo2"));

        Array<TextureRegion> diag = buscar(atlas, "diagnalDer2", "diagnalDer3");
        agregarLoop(EstadoAnimacion.WALK_DIAG_UP_RIGHT, diag);
        agregarLoop(EstadoAnimacion.WALK_DIAG_UP_LEFT, espejar(diag));

        agregarFrameEstatico(EstadoAnimacion.IDLE_DOWN, frameRespaldo);
        agregarFrameEstatico(EstadoAnimacion.IDLE_RIGHT, atlas.findRegion("DerIdle"));
        agregarFrameEstatico(EstadoAnimacion.IDLE_DIAG_UP_RIGHT, atlas.findRegion("diagonalDerIdle"));
        if (up.notEmpty()) agregarFrameEstatico(EstadoAnimacion.IDLE_UP, up.get(0));
        agregarFrameEstatico(EstadoAnimacion.IDLE_LEFT, espejar(atlas.findRegion("DerIdle")));
        agregarFrameEstatico(EstadoAnimacion.IDLE_DIAG_UP_LEFT, espejar(atlas.findRegion("diagonalDerIdle")));

        // Acciones opcionales: acepta "attack" con índices o "attack1", "attack2"...
        for (EstadoAnimacion estado : ACCIONES) {
            Array<TextureRegion> frames = buscarAccion(atlas, estado.name().toLowerCase());
            if (frames.isEmpty()) frames = buscarAccion(atlas, estado.name());
            if (frames.notEmpty()) agregarAnimacion(estado, new Animation<>(0.08f, frames, Animation.PlayMode.NORMAL));
        }

        setDefaultEstado(EstadoAnimacion.IDLE_DOWN);
    }

    private Array<TextureRegion> buscarAccion(TextureAtlas atlas, String nombre) {
        Array<TextureRegion> frames = new Array<>();
        frames.addAll(atlas.findRegions(nombre));
        if (frames.isEmpty()) {
            for (int i = 1; ; i++) {
                TextureRegion r = atlas.findRegion(nombre + i);
                if (r == null) break;
                frames.add(r);
            }
        }
        return frames;
    }

    private Array<TextureRegion> buscar(TextureAtlas atlas, String... nombres) {
        Array<TextureRegion> frames = new Array<>();
        for (String n : nombres) {
            TextureRegion r = atlas.findRegion(n);
            if (r != null) frames.add(r);
        }
        return frames;
    }

    private void agregarLoop(EstadoAnimacion estado, Array<TextureRegion> frames) {
        if (frames.notEmpty()) agregarAnimacion(estado, new Animation<>(0.2f, frames, Animation.PlayMode.LOOP));
    }

    private Array<TextureRegion> espejar(Array<TextureRegion> frames) {
        Array<TextureRegion> out = new Array<>();
        for (TextureRegion r : frames) out.add(espejar(r));
        return out;
    }

    private TextureRegion espejar(TextureRegion r) {
        if (r == null) return null;
        TextureRegion flip = new TextureRegion(r);
        flip.flip(true, false);
        return flip;
    }
}
