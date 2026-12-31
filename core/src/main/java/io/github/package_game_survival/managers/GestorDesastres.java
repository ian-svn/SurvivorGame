package io.github.package_game_survival.managers;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.desastres.Charco;
import io.github.package_game_survival.desastres.EfectoVentisca;
import io.github.package_game_survival.desastres.MeteoritoLunar;
import io.github.package_game_survival.desastres.OndaSismica;
import io.github.package_game_survival.desastres.Tornado;
import io.github.package_game_survival.entidades.mapas.Escenario;
import io.github.package_game_survival.entidades.objetos.Cama;
import io.github.package_game_survival.entidades.objetos.Hoguera;
import io.github.package_game_survival.entidades.objetos.Objeto;
import io.github.package_game_survival.entidades.seres.jugadores.Hud;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.managers.Audio.AudioManager;

import static io.github.package_game_survival.managers.PathManager.TORNADO_ATLAS;

public class GestorDesastres {

    public enum TipoDesastre { VENTISCA, TORNADO, INUNDACION, TERREMOTO, LLUVIA_LUNAR }

    private final Escenario escenario;
    private final Jugador jugador;
    private final Hud hud;
    private final EfectoVentisca efectoVentisca;

    private boolean activaVentisca = false;
    private boolean activaTornado = false;
    private boolean activaInundacion = false;
    private boolean activaTerremoto = false;
    private boolean activaLluvia = false;
    private float timerLluvia;
    private float avisoTerremoto;
    private int ondasPendientes;
    private float timerOnda;
    private final Array<MeteoritoLunar> meteoritos = new Array<>();
    private final Pool<MeteoritoLunar> poolMeteoritos = new Pool<>(8, 32) {
        @Override protected MeteoritoLunar newObject() { return new MeteoritoLunar(); }
    };
    private final Array<OndaSismica> ondas = new Array<>();
    private final Pool<OndaSismica> poolOndas = new Pool<>(4, 12) {
        @Override protected OndaSismica newObject() { return new OndaSismica(); }
    };
    private final Vector2 posAux = new Vector2();

    private Array<TipoDesastre> bolsaDesastres;
    private int contadorNoches = 0;
    private boolean esDeNochePrevio = false;
    private boolean eventoNocheActivado = false;

    private float fuerzaTemblor = 0;

    private final Rectangle rectAux = new Rectangle();

    private final int VELOCIDAD_AGUA = 60;
    public GestorDesastres(Escenario escenario, Jugador jugador, Hud hud) {
        this.escenario = escenario;
        this.jugador = jugador;
        this.hud = hud;
        this.efectoVentisca = new EfectoVentisca(escenario.getAncho(), escenario.getAlto(), jugador);

        try {
            AudioManager.getControler().loadSound("viento", PathManager.VIENTO_SOUND);
        } catch (Exception e) {}

        llenarBolsaDesastres();
    }

    private void llenarBolsaDesastres() {
        bolsaDesastres = new Array<>();
        for (TipoDesastre tipo : TipoDesastre.values()) {
            bolsaDesastres.add(tipo);
        }
        bolsaDesastres.shuffle();
    }

    public void update(float delta) {
        if (escenario.getGestorTiempo().isEclipseFinal()) return;
        boolean esDeNoche = escenario.getGestorTiempo().esDeNoche();
        gestionarCicloNoche(esDeNoche);

        if (!esDeNoche) {
            if (activaVentisca || activaTornado || activaInundacion || activaTerremoto || activaLluvia) {
                limpiarTodosLosDesastres();
            }
        }

        actualizarEfectos(delta);
        actualizarLluviaYSismo(delta);
    }

    private void gestionarCicloNoche(boolean esDeNoche) {
        if (esDeNoche && !esDeNochePrevio) {
            contadorNoches++;
            eventoNocheActivado = false;
        }
        esDeNochePrevio = esDeNoche;

        if (esDeNoche && !eventoNocheActivado && contadorNoches > 0) {
            int dia = escenario.getGestorTiempo().getDia();
            activarEventoAleatorio(dia == 4);
            eventoNocheActivado = true;
        }
    }

    private void actualizarEfectos(float delta) {
        if (activaVentisca) {
            var cam = escenario.getCamara();
            efectoVentisca.update(delta, cam.position.x, cam.position.y, cam.viewportWidth * cam.zoom, cam.viewportHeight * cam.zoom);
        }

        if (fuerzaTemblor > 0) {
            if (activaTerremoto && fuerzaTemblor < 1.5f) fuerzaTemblor = 1.5f;
            escenario.triggerShake(fuerzaTemblor, 0.1f);
            fuerzaTemblor = MathUtils.lerp(fuerzaTemblor, 0, delta * 3);
        }

        gestionarVelocidadGlobal();
    }

    /** Usa un multiplicador para no pisar los bonos de velocidad ganados durante el desastre. */
    private void gestionarVelocidadGlobal() {
        float mult = 1f;
        if (activaTerremoto) mult = 0.6f;
        else if (activaInundacion && jugadorPisaAgua()) mult = Math.min(1f, VELOCIDAD_AGUA / (float) Math.max(1, jugador.getVelocidadBase()));
        jugador.setMultiplicadorVelocidad(mult);
    }
    private boolean jugadorPisaAgua() {
        for (Actor actor : escenario.getStageMundo().getActors()) {
            if (actor instanceof Charco) {
                if (((Charco) actor).estaPisando(jugador)) return true;
            }
        }
        return false;
    }

    private void activarEventoAleatorio(boolean doble) {
        int cantidad = doble ? 2 : 1;
        StringBuilder aviso = new StringBuilder("PELIGRO! ");

        for (int i = 0; i < cantidad; i++) {
            if (bolsaDesastres.isEmpty()) llenarBolsaDesastres();
            TipoDesastre tipo = bolsaDesastres.pop();
            ejecutarDesastre(tipo);
            aviso.append(tipo.name()).append(i < cantidad - 1 ? " + " : "");
        }

        if (hud != null) hud.mostrarAvisoDesastre(aviso.toString());
    }

    private void ejecutarDesastre(TipoDesastre tipo) {
        switch (tipo) {
            case VENTISCA:
                activaVentisca = true;
                efectoVentisca.setActivo(true);
                efectoVentisca.setIntensidadCeguera(0.5f);
                try { AudioManager.getControler().loopSound("viento"); } catch(Exception e){}
                break;
            case TORNADO:
                activaTornado = true;
                spawnTornados(2);
                break;
            case INUNDACION:
                activaInundacion = true;
                spawnInundacionGrid();
                break;
            case TERREMOTO:
                activaTerremoto = true;
                avisoTerremoto = 1.2f;
                ondasPendientes = 3;
                timerOnda = 0f;
                destruirLootSuelo();
                if (hud != null) hud.mostrarAvisoDesastre("TERREMOTO");
                break;
            case LLUVIA_LUNAR:
                activaLluvia = true;
                timerLluvia = 0.4f;
                break;
        }
        if (activaVentisca && activaInundacion) {
            efectoVentisca.setMultiplicadorFrio(2f);
            congelarCharcos();
        }
    }

    private void destruirLootSuelo() {
        Array<Objeto> objetos = escenario.getObjetos();
        for (int i = objetos.size - 1; i >= 0; i--) {
            Objeto obj = objetos.get(i);
            if (obj instanceof Cama || obj instanceof Hoguera) continue;
            obj.delete();
            objetos.removeIndex(i);
        }
        fuerzaTemblor = 3.0f;
    }

    private void congelarCharcos() {
        for (Actor a : escenario.getStageMundo().getActors()) {
            if (a instanceof Charco c) c.convertirEnHielo();
        }
    }

    private void spawnTornados(int cantidad) {
        TextureAtlas atlas = io.github.package_game_survival.managers.Assets.get(TORNADO_ATLAS, TextureAtlas.class);
        float anguloBase = MathUtils.random(0, 360);
        for (int i = 0; i < cantidad; i++) {
            float angulo = anguloBase + (360f / cantidad) * i;
            float dist = 500f;
            float x = jugador.getX() + MathUtils.cosDeg(angulo) * dist;
            float y = jugador.getY() + MathUtils.sinDeg(angulo) * dist;

            Tornado tornado = new Tornado(x, y, atlas, jugador);
            tornado.agregarAlMundo(escenario);
        }
    }

    private void spawnInundacionGrid() {
        com.badlogic.gdx.graphics.Texture tex = io.github.package_game_survival.managers.Assets.get(io.github.package_game_survival.managers.PathManager.AGUA_TEXTURE, com.badlogic.gdx.graphics.Texture.class);
        int cols = 12, filas = 12;
        float cw = escenario.getAncho()/cols;
        float ch = escenario.getAlto()/filas;

        for(int c=0; c<cols; c++) {
            for(int f=0; f<filas; f++) {
                if(MathUtils.randomBoolean(0.65f)) {
                    intentarPonerCharco(c, f, cw, ch, tex);
                }
            }
        }
    }

    private void intentarPonerCharco(int c, int f, float cw, float ch, com.badlogic.gdx.graphics.Texture tex) {
        boolean ok = false;
        int intentos = 0;
        while(!ok && intentos < 5) {
            intentos++;
            float w = MathUtils.random(50, 110);
            float h = MathUtils.random(50, 110);
            float x = (c*cw) + MathUtils.random(0, cw-w);
            float y = (f*ch) + MathUtils.random(0, ch-h);
            rectAux.set(x,y,w,h);
            if(esSitioLibre(rectAux)) {
                Charco charco = new Charco(x, y, w, h, tex, jugador);
                charco.agregarAlMundo(escenario);
                charco.toBack();
                ok = true;
            }
        }
    }

    private boolean esSitioLibre(Rectangle r) {
        if (escenario.colisionaConSolido(r)) return false;
        for(Actor a : escenario.getStageMundo().getActors())
            if(a instanceof Charco && r.overlaps(((Charco)a).getRectColision())) return false;
        return true;
    }

    public void limpiarTodosLosDesastres() {
        if (activaVentisca) {
            try { AudioManager.getControler().stopSound("viento"); } catch(Exception e){}
        }

        activaVentisca = false; activaTornado = false; activaInundacion = false; activaTerremoto = false;
        activaLluvia = false;
        avisoTerremoto = 0f;
        ondasPendientes = 0;
        efectoVentisca.setActivo(false);
        poolMeteoritos.freeAll(meteoritos); meteoritos.clear();
        poolOndas.freeAll(ondas); ondas.clear();

        jugador.setMultiplicadorVelocidad(1f);
        fuerzaTemblor = 0;
        Array<Actor> actores = escenario.getStageMundo().getActors();
        for(int i=actores.size-1; i>=0; i--) {
            Actor a = actores.get(i);
            if(a instanceof Tornado) {
                ((Tornado)a).delete();
            } else if(a instanceof Charco) {
                ((Charco)a).delete();
            }
        }
    }

    public void draw(Batch batch) {
        for (int i = 0; i < meteoritos.size; i++) meteoritos.get(i).draw(batch);
        for (int i = 0; i < ondas.size; i++) ondas.get(i).draw(batch);
        if (efectoVentisca.isActivo()) {
            var cam = escenario.getCamara();
            efectoVentisca.draw(batch, cam.position.x, cam.position.y, cam.viewportWidth * cam.zoom, cam.viewportHeight * cam.zoom);
        }
    }

    private void actualizarLluviaYSismo(float delta) {
        if (activaLluvia) {
            timerLluvia -= delta;
            if (timerLluvia <= 0f) {
                timerLluvia = 2.8f;
                int n = MathUtils.random(2, 3);
                for (int i = 0; i < n; i++) spawnMeteorito();
            }
        }
        for (int i = meteoritos.size - 1; i >= 0; i--) {
            if (!meteoritos.get(i).update(delta, escenario)) poolMeteoritos.free(meteoritos.removeIndex(i));
        }
        if (activaTerremoto) {
            if (avisoTerremoto > 0f) {
                avisoTerremoto -= delta;
                fuerzaTemblor = 2.2f;
            } else if (ondasPendientes > 0) {
                timerOnda -= delta;
                if (timerOnda <= 0f) {
                    spawnOnda();
                    ondasPendientes--;
                    timerOnda = 0.85f;
                }
            }
        }
        for (int i = ondas.size - 1; i >= 0; i--) {
            if (!ondas.get(i).update(delta, escenario)) poolOndas.free(ondas.removeIndex(i));
        }
    }

    private void spawnMeteorito() {
        float x = jugador.getCentroX() + MathUtils.random(-220f, 220f);
        float y = jugador.getY() + MathUtils.random(-160f, 160f);
        x = MathUtils.clamp(x, 40f, escenario.getAncho() - 40f);
        y = MathUtils.clamp(y, 40f, escenario.getAlto() - 40f);
        MeteoritoLunar m = poolMeteoritos.obtain();
        m.init(x, y);
        meteoritos.add(m);
    }

    private void spawnOnda() {
        OndaSismica o = poolOndas.obtain();
        o.init(jugador.getCentroX(), jugador.getY(), 340f, 220f);
        ondas.add(o);
        fuerzaTemblor = 4f;
    }

    public void dispose() {
        efectoVentisca.dispose();
    }
}
