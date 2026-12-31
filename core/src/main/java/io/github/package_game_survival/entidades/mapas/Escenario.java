package io.github.package_game_survival.entidades.mapas;

import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.entidades.efectos.ZonaFuego;
import io.github.package_game_survival.managers.GraficosProcedurales;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.math.Vector3;
import io.github.package_game_survival.entidades.efectos.EfectoProcedural;
import io.github.package_game_survival.entidades.efectos.Proyectil;
import com.badlogic.gdx.graphics.Color;
import io.github.package_game_survival.managers.PathManager;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.entidades.efectos.TextoFlotante;
import io.github.package_game_survival.algoritmos.FlowField;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;

import com.badlogic.gdx.graphics.glutils.FrameBuffer;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import io.github.package_game_survival.desastres.Charco;
import io.github.package_game_survival.entidades.bloques.*;
import io.github.package_game_survival.entidades.efectos.EfectoVisual;
import io.github.package_game_survival.entidades.objetos.*;
import io.github.package_game_survival.entidades.objetos.Hoguera;
import io.github.package_game_survival.entidades.seres.animales.*;
import io.github.package_game_survival.entidades.seres.enemigos.*;
import io.github.package_game_survival.entidades.seres.jugadores.Hud;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.BrilloManager;
import io.github.package_game_survival.managers.GestorDesastres;
import io.github.package_game_survival.managers.GestorSpawneo;
import io.github.package_game_survival.managers.GestorTiempo;

import java.util.Comparator;

public class Escenario implements IMundoJuego, Disposable {

    private final Stage stageMundo;
    private Stage stageUI;
    private final Jugador jugador;
    private final Hud hud;

    private final GestorTiempo gestorTiempo;
    private final GestorSpawneo gestorSpawneo;
    private final GestorDesastres gestorDesastres;

    private final Array<Bloque> bloques = new Array<>();
    private final Array<Enemigo> enemigos = new Array<>();
    private final Array<Animal> animales = new Array<>();
    private final Array<Objeto> objetos = new Array<>();
    private final Mapa mapa;
    private final FlowField flowField;

    private final Array<TextoFlotante> textos = new Array<>();
    private final Pool<TextoFlotante> poolTextos = new Pool<>(32, 128) {
        @Override protected TextoFlotante newObject() { return new TextoFlotante(); }
    };
    private final BitmapFont fuenteMundo;
    private boolean pausado = false;
    private JefeBeta jefe;
    private boolean eclipseIniciado = false;
    private float esperaVictoria = 1.6f;

    private final Array<OrbeExperiencia> orbes = new Array<>(false, 64);
    private final Pool<OrbeExperiencia> poolOrbes = new Pool<>(64, 256) {
        @Override protected OrbeExperiencia newObject() { return new OrbeExperiencia(); }
    };
    private final Array<ZonaFuego> zonasFuego = new Array<>(false, 8);
    private final Pool<ZonaFuego> poolFuego = new Pool<>(8, 32) {
        @Override protected ZonaFuego newObject() { return new ZonaFuego(); }
    };
    private final Array<io.github.package_game_survival.desastres.BaldosaHielo> baldosas = new Array<>(false, 16);
    private final Pool<io.github.package_game_survival.desastres.BaldosaHielo> poolHielo = new Pool<>(16, 64) {
        @Override protected io.github.package_game_survival.desastres.BaldosaHielo newObject() {
            return new io.github.package_game_survival.desastres.BaldosaHielo();
        }
    };
    private float calorHogueraApagado;

    private final Array<Proyectil> proyectiles = new Array<>(false, 32);
    private final Pool<Proyectil> poolProyectiles = new Pool<>(32, 128) {
        @Override protected Proyectil newObject() { return new Proyectil(); }
    };
    private final Array<EfectoProcedural> efectos = new Array<>(false, 64);
    private final Pool<EfectoProcedural> poolEfectos = new Pool<>(64, 256) {
        @Override protected EfectoProcedural newObject() { return new EfectoProcedural(); }
    };

    private float shakeIntensidad, shakeDuracion, shakeRestante;
    private final Vector2 offsetShake = new Vector2();
    private float hitstopRestante;
    private float tiempoLuz;
    private final Vector3 proyeccion = new Vector3();
    private final Array<Hoguera> hogueras = new Array<>();
    private final Comparator<Actor> comparadorProfundidad;

    private float anchoMundo, altoMundo;

    public Escenario(Stage stageMundo, Jugador jugador, Hud hud) {
        this.stageMundo = stageMundo;
        this.jugador = jugador;
        this.hud = hud;

        this.mapa = new Mapa();
        anchoMundo = mapa.getAnchoPixeles();
        altoMundo = mapa.getAltoPixeles();
        this.flowField = new FlowField(mapa.getGrillaSolidos(), Mapa.TAM_TILE);
        Skin skinTooltip = Assets.get(PathManager.TOOLTIP, Skin.class);
        this.fuenteMundo = skinTooltip != null ? skinTooltip.getFont("lexend") : null;

        this.gestorTiempo = new GestorTiempo();
        if(hud != null) hud.setGestorTiempo(gestorTiempo);

        this.gestorDesastres = new GestorDesastres(this, jugador, hud);

        this.comparadorProfundidad = (a1, a2) -> {
            boolean a1Top = (a1 instanceof EfectoVisual);
            boolean a2Top = (a2 instanceof EfectoVisual);
            if(a1Top && !a2Top) return 1;
            if(!a1Top && a2Top) return -1;

            boolean a1Bot = (a1 instanceof Charco);
            boolean a2Bot = (a2 instanceof Charco);
            if(a1Bot && !a2Bot) return -1;
            if(!a1Bot && a2Bot) return 1;

            return Float.compare(a2.getY(), a1.getY());
        };

        inicializarObjetosFijos(); // (Solo la cama)
        inicializarBloquesDesdeMapa(); // (Aquí se carga la hoguera)
        agregarEntidadesAlStage();

        this.gestorSpawneo = new GestorSpawneo(this, anchoMundo, altoMundo);
    }

    public void renderConShader(OrthographicCamera camara, float delta) {
        actualizarEfectosCamara(delta);

        float deltaMundo = pausado ? 0f : delta;
        if (hitstopRestante > 0f) {
            hitstopRestante -= delta;
            deltaMundo = 0f;
        }
        if (deltaMundo > 0f) actualizarMundo(deltaMundo);
        tiempoLuz += delta;
        BrilloManager.setBrillo(gestorTiempo.getFactorBrillo());
        boolean conShader = BrilloManager.disponible();
        Viewport vp = stageMundo.getViewport();

        if (conShader) {
            FrameBuffer fbo = BrilloManager.getFBO();
            fbo.begin();
            Gdx.gl.glClearColor(0, 0, 0, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        }
        vp.apply();
        dibujarMundo(camara);

        if (conShader) {
            BrilloManager.getFBO().end();
            recolectarLuces(camara, vp);
            BrilloManager.componer();
        } else if (BrilloManager.getBrillo() < 1f) {
            // Respaldo sin shader: oscurecimiento plano.
            Batch b = stageMundo.getBatch();
            b.setProjectionMatrix(camara.combined);
            b.begin();
            float vw = camara.viewportWidth * camara.zoom, vh = camara.viewportHeight * camara.zoom;
            GraficosProcedurales.rect(b, camara.position.x - vw / 2f, camara.position.y - vh / 2f, vw, vh,
                0.02f, 0.03f, 0.1f, 1f - BrilloManager.getBrillo());
            b.setColor(Color.WHITE);
            b.end();
        }

        if (stageUI != null) {
            stageUI.getViewport().apply();
            stageUI.act(delta);
            stageUI.draw();
        }
    }

    private void recolectarLuces(OrthographicCamera camara, Viewport vp) {
        BrilloManager.limpiarLuces();
        if (jugador != null && !jugador.isMuerto()) {
            agregarLuz(camara, vp, jugador.getCentroX(), jugador.getCentroY(), 150f, 0.42f, 0.42f, 0.5f);
        }
        if (jefe != null && !jefe.isMuerto()) {
            agregarLuz(camara, vp, jefe.getCentroX(), jefe.getCentroY(), 160f, 0.35f, 0.55f, 0.8f);
        }
        for (int i = 0; i < hogueras.size; i++) {
            Hoguera h = hogueras.get(i);
            if (h.getStage() == null) continue;
            float parpadeo = MathUtils.sin(tiempoLuz * 7f + i * 1.7f) * 0.04f + MathUtils.sin(tiempoLuz * 13f + i) * 0.025f;
            agregarLuz(camara, vp, h.getCentroX(), h.getY() + 14f, 190f * (1f + parpadeo), 1.0f, 0.62f, 0.3f);
        }
        for (int i = 0; i < zonasFuego.size; i++) {
            ZonaFuego z = zonasFuego.get(i);
            float k = z.getIntensidad();
            agregarLuz(camara, vp, z.getX(), z.getY(), 80f, 0.9f * k, 0.5f * k, 0.2f * k);
        }
        for (int i = 0; i < proyectiles.size; i++) {
            Proyectil p = proyectiles.get(i);
            if (!p.getTipo().emiteLuz) continue;
            Color c = p.getColor();
            agregarLuz(camara, vp, p.getX(), p.getY(), 70f, c.r * 0.8f, c.g * 0.8f, c.b * 0.8f);
        }
    }

    private void agregarLuz(OrthographicCamera camara, Viewport vp, float x, float y, float radio, float r, float g, float b) {
        if (!BrilloManager.hayLugarParaLuz()) return;
        float escala = vp.getScreenWidth() / (camara.viewportWidth * camara.zoom);
        proyeccion.set(x, y, 0);
        camara.project(proyeccion, vp.getScreenX(), vp.getScreenY(), vp.getScreenWidth(), vp.getScreenHeight());
        float rp = radio * escala;
        FrameBuffer fbo = BrilloManager.getFBO();
        if (proyeccion.x < -rp || proyeccion.y < -rp || proyeccion.x > fbo.getWidth() + rp || proyeccion.y > fbo.getHeight() + rp) return;
        BrilloManager.agregarLuz(proyeccion.x, proyeccion.y, rp, r, g, b);
    }

    private void dibujarMundo(OrthographicCamera camara) {
        mapa.render(camara);

        // Capa de suelo: telégrafos debajo de las entidades.
        Batch batchSuelo = stageMundo.getBatch();
        batchSuelo.setProjectionMatrix(camara.combined);
        batchSuelo.begin();
        for (int i = 0; i < baldosas.size; i++) baldosas.get(i).draw(batchSuelo);
        for (int i = 0; i < zonasFuego.size; i++) zonasFuego.get(i).draw(batchSuelo);
        for (int i = 0; i < orbes.size; i++) orbes.get(i).draw(batchSuelo);
        for (int i = 0; i < enemigos.size; i++) {
            Enemigo e = enemigos.get(i);
            if (e.estaAtacando()) e.getHabilidadPrincipal().dibujarTelegrafo(batchSuelo);
        }
        for (int i = 0; i < proyectiles.size; i++) proyectiles.get(i).dibujarTelegrafo(batchSuelo);
        batchSuelo.setColor(Color.WHITE);
        batchSuelo.end();

        stageMundo.getBatch().setProjectionMatrix(camara.combined);
        stageMundo.getBatch().setColor(1, 1, 1, 1);
        stageMundo.draw();

        Batch batch = stageMundo.getBatch();
        batch.setProjectionMatrix(camara.combined);
        batch.begin();
        for (int i = 0; i < proyectiles.size; i++) proyectiles.get(i).draw(batch);
        for (int i = 0; i < efectos.size; i++) efectos.get(i).draw(batch);
        gestorDesastres.draw(batch);
        if (fuenteMundo != null) {
            for (int i = 0; i < textos.size; i++) textos.get(i).draw(batch, fuenteMundo);
        }
        batch.end();

    }
    private void actualizarMundo(float delta) {
        if(jugador != null) {
            jugador.setSintiendoCalor(false);
            jugador.resetSlowTerreno();
            Rectangle r = jugador.getRectColision();
            flowField.update(delta, r.x + r.width / 2f, r.y + r.height / 2f);
        }
        if (calorHogueraApagado > 0f) {
            calorHogueraApagado -= delta;
            if (calorHogueraApagado <= 0f) {
                for (int i = 0; i < hogueras.size; i++) hogueras.get(i).setCalorActivo(true);
            }
        }

        stageMundo.act(delta);
        stageMundo.getActors().sort(comparadorProfundidad);

        gestorTiempo.update(delta);
        if (gestorTiempo.isEclipseFinal()) actualizarEclipse(delta);
        gestorSpawneo.update(delta);
        gestorDesastres.update(delta);

        for (int i = objetos.size - 1; i >= 0; i--) {
            if (objetos.get(i).isMarcadoParaBorrar()) objetos.removeIndex(i);
        }
        for (int i = animales.size - 1; i >= 0; i--) {
            if (animales.get(i).isMuerto()) animales.removeIndex(i);
        }
        for (int i = zonasFuego.size - 1; i >= 0; i--) {
            if (!zonasFuego.get(i).update(delta, this)) poolFuego.free(zonasFuego.removeIndex(i));
        }
        for (int i = baldosas.size - 1; i >= 0; i--) {
            if (!baldosas.get(i).update(delta, this)) poolHielo.free(baldosas.removeIndex(i));
        }
        for (int i = orbes.size - 1; i >= 0; i--) {
            if (!orbes.get(i).update(delta, jugador)) poolOrbes.free(orbes.removeIndex(i));
        }
        for (int i = proyectiles.size - 1; i >= 0; i--) {
            if (!proyectiles.get(i).update(delta, this)) poolProyectiles.free(proyectiles.removeIndex(i));
        }
        for (int i = efectos.size - 1; i >= 0; i--) {
            if (!efectos.get(i).update(delta)) poolEfectos.free(efectos.removeIndex(i));
        }
        for (int i = textos.size - 1; i >= 0; i--) {
            if (!textos.get(i).update(delta)) poolTextos.free(textos.removeIndex(i));
        }
    }

    private void actualizarEclipse(float delta) {
        if (!eclipseIniciado) {
            eclipseIniciado = true;
            gestorDesastres.limpiarTodosLosDesastres();
            for (int i = enemigos.size - 1; i >= 0; i--) enemigos.get(i).remove();
            enemigos.clear();
            poolProyectiles.freeAll(proyectiles);
            proyectiles.clear();
            if (hud != null) hud.mostrarAvisoDesastre("ECLIPSE FINAL");
            spawnearJefe();
            triggerShake(8f, 1f);
            AudioManager.getControler().playSound("jefe");
            if (PathManager.existe(PathManager.JEFE_MUSIC)) {
                AudioManager.getControler().changeMusic("jefeMusic", PathManager.JEFE_MUSIC, true);
            }
            return;
        }
        if (jefe != null && jefe.isMuerto()) {
            if (enemigos.notEmpty() || proyectiles.notEmpty()) {
                for (int i = enemigos.size - 1; i >= 0; i--) enemigos.get(i).remove();
                enemigos.clear();
                poolProyectiles.freeAll(proyectiles);
                proyectiles.clear();
            }
            esperaVictoria -= delta;
            if (esperaVictoria <= 0f) gestorTiempo.declararVictoria();
        }
    }

    private void spawnearJefe() {
        jefe = new JefeBeta(anchoMundo / 2f - 32f, altoMundo / 2f - 40f);
        float cx = jefe.getX(), cy = jefe.getY();
        // Busca el punto libre más cercano al centro.
        busqueda:
        for (int radio = 0; radio < 400; radio += 16) {
            for (int a = 0; a < 360; a += 30) {
                jefe.setPosition(cx + MathUtils.cosDeg(a) * radio, cy + MathUtils.sinDeg(a) * radio);
                if (!colisionaConSolido(jefe.getRectColision())) break busqueda;
            }
        }
        jefe.agregarAlMundo(this);
        enemigos.add(jefe);
        crearEfecto(EfectoProcedural.Forma.ONDA, jefe.getCentroX(), jefe.getCentroY(), 160f, 0.8f, JefeBeta.COLOR_HIELO);
        if (hud != null) hud.setJefe(jefe);
    }

    public boolean isJefeDerrotado() { return jefe != null && jefe.isMuerto(); }

    @Override
    public void triggerHitstopEpico(float duracion) {
        hitstopRestante = Math.max(hitstopRestante, duracion);
    }

    private void actualizarEfectosCamara(float delta) {
        if (shakeRestante > 0f) {
            shakeRestante -= delta;
            float fuerza = shakeIntensidad * MathUtils.clamp(shakeRestante / shakeDuracion, 0f, 1f);
            offsetShake.set(MathUtils.random(-fuerza, fuerza), MathUtils.random(-fuerza, fuerza));
        } else {
            shakeIntensidad = 0f;
            offsetShake.setZero();
        }
    }

    @Override
    public void triggerShake(float intensidad, float duracion) {
        if (duracion <= 0f) return;
        float actual = shakeRestante > 0f ? shakeIntensidad * (shakeRestante / shakeDuracion) : 0f;
        if (intensidad < actual) return;
        shakeIntensidad = intensidad;
        shakeDuracion = duracion;
        shakeRestante = duracion;
    }

    @Override
    public void triggerHitstop(float duracion) {
        hitstopRestante = Math.max(hitstopRestante, MathUtils.clamp(duracion, 0.03f, 0.05f));
    }

    @Override public Vector2 getOffsetShake() { return offsetShake; }

    @Override
    public Proyectil crearProyectil() {
        Proyectil p = poolProyectiles.obtain();
        proyectiles.add(p);
        return p;
    }

    @Override public Array<Proyectil> getProyectiles() { return proyectiles; }

    @Override
    public void crearEfecto(EfectoProcedural.Forma forma, float x, float y, float radio, float duracion, Color color) {
        agregarEfecto(forma, x, y, 0f, 0f, radio, duracion, color);
        if (forma == EfectoProcedural.Forma.ONDA) {
            for (int i = 0; i < 8; i++) {
                float a = MathUtils.random(MathUtils.PI2), v = MathUtils.random(60f, 160f);
                agregarEfecto(EfectoProcedural.Forma.PARTICULA, x, y, MathUtils.cos(a) * v, MathUtils.sin(a) * v,
                    2.5f, MathUtils.random(0.25f, 0.5f), color);
            }
        }
    }

    @Override
    public void crearRayo(float x1, float y1, float x2, float y2, Color color) {
        agregarEfecto(EfectoProcedural.Forma.RAYO, x1, y1, x2, y2, 1.6f, 0.25f, color);
        agregarEfecto(EfectoProcedural.Forma.DESTELLO, x2, y2, 0f, 0f, 20f, 0.25f, color);
    }

    private void agregarEfecto(EfectoProcedural.Forma forma, float x, float y, float x2, float y2, float radio, float duracion, Color color) {
        EfectoProcedural e = poolEfectos.obtain();
        e.init(forma, x, y, x2, y2, radio, duracion, color);
        efectos.add(e);
    }

    @Override
    public void crearOrbeExperiencia(float x, float y, int valor) {
        OrbeExperiencia o = poolOrbes.obtain();
        o.init(x, y, valor);
        orbes.add(o);
    }

    @Override
    public void crearZonaFuego(float x, float y, float radio, float duracion, int danio) {
        ZonaFuego z = poolFuego.obtain();
        z.init(x, y, radio, duracion, danio);
        zonasFuego.add(z);
    }

    @Override
    public void crearBaldosaHielo(float x, float y, float radio, float duracion, float slow) {
        var b = poolHielo.obtain();
        b.init(x, y, radio, duracion, slow);
        baldosas.add(b);
    }

    @Override
    public void evaporarCharcosEn(float x, float y, float radio) {
        Array<Actor> actores = stageMundo.getActors();
        float r2 = radio * radio;
        for (int i = actores.size - 1; i >= 0; i--) {
            Actor a = actores.get(i);
            if (a instanceof Charco c && Vector2.dst2(x, y, c.getX() + c.getWidth() / 2f, c.getY() + c.getHeight() / 2f) <= r2) {
                c.evaporar();
            }
        }
    }

    @Override
    public void apagarCalorHoguera(float segundos) {
        calorHogueraApagado = Math.max(calorHogueraApagado, segundos);
        for (int i = 0; i < hogueras.size; i++) hogueras.get(i).setCalorActivo(false);
    }

    @Override
    public boolean hogueraCalorActivo() { return calorHogueraApagado <= 0f; }

    @Override
    public float hogueraX() { return hogueras.isEmpty() ? 0f : hogueras.first().getCentroX(); }

    @Override
    public float hogueraY() { return hogueras.isEmpty() ? 0f : hogueras.first().getY(); }

    public void setPausado(boolean pausado) { this.pausado = pausado; }

    @Override
    public void mostrarTexto(CharSequence texto, float x, float y, TextoFlotante.Tipo tipo) {
        TextoFlotante t = poolTextos.obtain();
        t.init(texto, x, y, tipo, fuenteMundo);
        textos.add(t);
    }

    @Override
    public void mostrarNumero(int valor, float x, float y, TextoFlotante.Tipo tipo) {
        TextoFlotante t = poolTextos.obtain();
        t.init(valor, x, y, tipo);
        textos.add(t);
    }

    private void inicializarObjetosFijos() {
        Cama cama = new Cama(400, 300);
        objetos.add(cama);
        // ELIMINADO: Hoguera hoguera = new Hoguera(500, 300); objetos.add(hoguera);
        // Ahora se carga desde el mapa (Tiled)
    }

    private void inicializarBloquesDesdeMapa() {
        TiledMap tiledMap = mapa.getMapa();
        for (MapLayer layer : tiledMap.getLayers()) {
            if (!(layer instanceof TiledMapTileLayer)) continue;
            TiledMapTileLayer tileLayer = (TiledMapTileLayer) layer;

            for (int x = 0; x < tileLayer.getWidth(); x++) {
                for (int y = 0; y < tileLayer.getHeight(); y++) {
                    TiledMapTileLayer.Cell cell = tileLayer.getCell(x, y);
                    if (cell == null || cell.getTile() == null) continue;

                    var tile = cell.getTile();
                    var props = tile.getProperties();
                    float worldX = x * 32;
                    float worldY = y * 32;

                    // --- DETECCIÓN DE HOGUERA ---
                    // "cuando reconoce un 'bloqueAnimado' = true con el 'nombre' = 'hoguera'"
                    boolean esAnimado = props.get("bloqueAnimado", false, Boolean.class);
                    String nombre = props.get("nombre", String.class);

                    if (esAnimado && "hoguera".equals(nombre)) {
                        Hoguera h = new Hoguera(worldX, worldY);
                        // Al agregarla al mundo, la hoguera buscará al jugador para darle calor
                        objetos.add(h);
                        hogueras.add(h);

                        // Importante: Quitamos el tile estático para que se vea nuestro objeto animado
                        cell.setTile(null);
                        continue;
                    }

                    // --- OTROS BLOQUES ---
                    BloqueAnimado anim = BloqueAnimado.verificarCreacion(tile, worldX, worldY);
                    if (anim != null) {
                        bloques.add(anim);
                        cell.setTile(null);
                        continue;
                    }

                    boolean transitable = props.get("transitable", true, Boolean.class);
                    if (!transitable) {
                        String tipo = props.get("tipo", "bloque", String.class);
                        boolean destructible = props.get("destructible", false, Boolean.class);
                        String drop = props.get("objetoTirado", null, String.class);
                        Bloque b = destructible ? new BloqueDestructible(worldX, worldY, tipo, drop) : new BloqueNoTransitable(worldX, worldY, tipo);
                        bloques.add(b);
                    }
                }
            }
        }
    }

    private void agregarEntidadesAlStage() {
        for(Bloque b : bloques) b.agregarAlMundo(this);
        for(Objeto o : objetos) o.agregarAlMundo(this);
        jugador.agregarAlMundo(this);
    }

    @Override public float getAncho() { return anchoMundo; }
    @Override public float getAlto() { return altoMundo; }
    @Override public GestorTiempo getGestorTiempo() { return gestorTiempo; }
    @Override public Array<Bloque> getBloques() { return bloques; }
    @Override public Array<Enemigo> getEnemigos() { return enemigos; }
    @Override public Array<Objeto> getObjetos() { return objetos; }
    @Override public Jugador getJugador() { return jugador; }
    public Array<Animal> getAnimales() { return animales; }
    @Override public void agregarActor(Actor actor) { stageMundo.addActor(actor); }
    public void agregarActorUI(Actor actor) { if (stageUI != null) stageUI.addActor(actor); else stageMundo.addActor(actor); }
    public OrthographicCamera getCamara() { return (OrthographicCamera) stageMundo.getCamera(); }
    public Stage getStageMundo() { return stageMundo; }
    public Stage getStageUI() { return stageUI; }
    public void setStageUI(Stage s) { this.stageUI = s; }

    @Override public boolean colisionaConSolido(Rectangle rect) { return mapa.colisionaConSolido(rect); }
    @Override public FlowField getFlowField() { return flowField; }

    @Override public void dispose() {
        if(jugador != null) jugador.dispose();
        for(Enemigo e : enemigos) e.dispose();
        for(Objeto o : objetos) o.dispose();
        bloques.clear(); enemigos.clear(); animales.clear(); objetos.clear(); poolTextos.freeAll(textos); textos.clear();
        poolProyectiles.freeAll(proyectiles); proyectiles.clear();
        poolEfectos.freeAll(efectos); efectos.clear();
        poolOrbes.freeAll(orbes); orbes.clear();
        poolFuego.freeAll(zonasFuego); zonasFuego.clear();
        poolHielo.freeAll(baldosas); baldosas.clear();
        if(mapa != null) mapa.dispose();
        if(gestorDesastres != null) gestorDesastres.dispose();
    }
}
