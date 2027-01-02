package io.github.package_game_survival.pantallas;

import io.github.package_game_survival.managers.PerfilJugador;
import io.github.package_game_survival.roguelike.RegistroCartas;
import io.github.package_game_survival.roguelike.ModificadorRoguelike;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer; // CLAVE PARA TOOLTIPS
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;

import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.package_game_survival.entidades.mapas.Escenario;
import io.github.package_game_survival.entidades.objetos.Objeto;
import io.github.package_game_survival.entidades.seres.animales.Animal;
import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;

import io.github.package_game_survival.entidades.seres.jugadores.Guerrero;
import io.github.package_game_survival.entidades.seres.jugadores.Hud;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.BrilloManager;
import io.github.package_game_survival.managers.PathManager;
public class GameScreen implements Screen {

    private final MyGame game;
    private final FastMenuScreen fm;

    private final Stage stageMundo;
    private final Stage stageUI;
    private final FitViewport viewportUI;
    private final Hud hud;
    private final Jugador jugador;
    private final Escenario escenario;
    private final OrthographicCamera camara;

    // --- INPUT MULTIPLEXER ---
    private final InputMultiplexer inputMultiplexer;


    private boolean disposed = false;
    private boolean juegoTerminado = false;
    private final Vector2 camaraBase = new Vector2();
    private boolean camaraInicializada = false;
    private boolean pausadoPorMejora = false;
    private boolean reanudando = false;
    private final Array<ModificadorRoguelike> cartasSorteadas = new Array<>();


    private final CharacterSelectionScreen.TipoClase tipoClaseActual;

    public GameScreen(MyGame game, CharacterSelectionScreen.TipoClase tipoClase) {
        this.game = game;
        this.tipoClaseActual = tipoClase;



        this.stageMundo = new Stage(new FitViewport(MyGame.ANCHO_PANTALLA, MyGame.ALTO_PANTALLA));
        this.viewportUI = new FitViewport(MyGame.ANCHO_PANTALLA, MyGame.ALTO_PANTALLA);
        this.stageUI = new Stage(viewportUI);

        // CONFIGURACIÓN DE INPUT PARA QUE FUNCIONEN LOS TOOLTIPS Y LA UI
        inputMultiplexer = new InputMultiplexer();


        // Instanciación del Jugador
        float startX = MyGame.ANCHO_PANTALLA / 2;
        float startY = MyGame.ALTO_PANTALLA / 2;

        // Beta 1.0: el Guerrero es la única clase jugable.
        this.jugador = new Guerrero(startX, startY);
        this.jugador.aplicarDificultad(PerfilJugador.get().getUltimaDificultad());
        PerfilJugador.get().aplicarMejoras(this.jugador);

        this.hud = new Hud(game.batch, jugador, null);
        inputMultiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (juegoTerminado || pausadoPorMejora || hud.hayModal()) return false;
                if (amountY == 0f) return false;
                jugador.rotarSlot(amountY > 0f ? 1 : -1);
                return true;
            }
        });
        inputMultiplexer.addProcessor(hud.stage);  // Modal de cartas
        inputMultiplexer.addProcessor(stageUI);    // Botones de UI
        inputMultiplexer.addProcessor(stageMundo); // Actores del mundo (Tooltips)
        Gdx.input.setInputProcessor(inputMultiplexer);
        this.escenario = new Escenario(stageMundo, jugador, hud);
        this.escenario.setStageUI(stageUI);

        this.fm = new FastMenuScreen(game, this);
        this.camara = (OrthographicCamera) stageMundo.getCamera();
        this.camara.zoom = 0.6f;
        this.camara.update();



    }

    public CharacterSelectionScreen.TipoClase getTipoClaseActual() {
        return tipoClaseActual;
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);
        delta = Math.min(delta, 0.05f);
        actualizarCamara(delta);
        escenario.setPausado(pausadoPorMejora || reanudando || juegoTerminado);
        reanudando = false;
        escenario.renderConShader(camara, delta);

        hud.update(delta);
        hud.draw();

        stageUI.act(delta);
        if (disposed) return;
        stageUI.draw();

        if (escenario.getGestorTiempo().isJuegoGanado()) {
            if (!juegoTerminado) terminarJuego("GANASTE");
        } else if (juegoTerminado) {
            jugador.setEstrategia(null);
        } else {
            if(jugador.getVida() <= 0) terminarJuego("PERDISTE");
            else if (!pausadoPorMejora && jugador.tieneMejoraPendiente() && !escenario.isJefeDerrotado()) abrirSeleccionMejora();
        }

        if (!juegoTerminado && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(fm);
        }
    }

    /** Dibuja el mundo congelado para el menu de pausa. */
    public void renderPausado() {
        if (disposed) return;
        ScreenUtils.clear(0, 0, 0, 1);
        escenario.setPausado(true);
        escenario.renderConShader(camara, 0f);
        hud.draw();
        stageUI.draw();
    }

    private void actualizarCamara(float delta) {
        float zoom = camara.zoom;
        float vw = camara.viewportWidth * zoom;
        float vh = camara.viewportHeight * zoom;
        float x = limitarEje(jugador.getCentroX(), vw, escenario.getAncho());
        float y = limitarEje(jugador.getCentroY(), vh, escenario.getAlto());

        if (!camaraInicializada) {
            camaraBase.set(x, y);
            camaraInicializada = true;
        } else {
            float alpha = Math.min(1f, 7f * delta);
            camaraBase.set(MathUtils.lerp(camaraBase.x, x, alpha), MathUtils.lerp(camaraBase.y, y, alpha));
        }
        camaraBase.set(limitarEje(camaraBase.x, vw, escenario.getAncho()), limitarEje(camaraBase.y, vh, escenario.getAlto()));

        Vector2 shake = escenario.getOffsetShake();
        camara.position.set(camaraBase.x + shake.x, camaraBase.y + shake.y, 0);
        camara.update();
    }

    private float limitarEje(float valor, float vista, float mundo) {
        if (vista >= mundo) return mundo / 2f;
        return MathUtils.clamp(valor, vista / 2f, mundo - vista / 2f);
    }
    private void abrirSeleccionMejora() {
        jugador.consumirMejoraPendiente();
        RegistroCartas.sortear(jugador, 3, cartasSorteadas);
        if (cartasSorteadas.isEmpty()) return;
        pausadoPorMejora = true;
        escenario.setPausado(true);
        hud.mostrarSeleccionCartas(cartasSorteadas, carta -> {
            jugador.aplicarModificador(carta);
            pausadoPorMejora = false;
            reanudando = true; // evita que el mismo click dispare un ataque
        });
    }

    private void terminarJuego(String msg) {
        hud.ocultarSeleccionCartas();
        pausadoPorMejora = false;
        juegoTerminado = true;
        escenario.setPausado(true);
        AudioManager.getControler().stopSound("viento");

        boolean victoria = escenario.getGestorTiempo().isJuegoGanado();
        int dias = escenario.getGestorTiempo().getDiasSobrevividos();
        int fragmentos = PerfilJugador.get().registrarFinDeRun(victoria, escenario.getGestorTiempo().getDia(), dias, jugador.getKills());

        hud.mostrarResumenRun(msg, victoria, dias, jugador.getKills(), jugador.getNivel(), fragmentos,
            () -> salir(true), () -> salir(false));
    }

    private void salir(boolean reintentar) {
        if (disposed) return;
        game.prepararViewportUI();
        dispose();
        if (reintentar) {
            game.setScreen(new GameScreen(game, tipoClaseActual));
            AudioManager.getControler().changeMusic("gameMusic", PathManager.GAME_MUSIC, true);
        } else {
            game.setScreen(new MenuScreen(game));
            AudioManager.getControler().changeMusic("menuMusic", PathManager.MENU_MUSIC, true);
        }
        PerfilJugador.get().aplicarAudio();
    }
    public OrthographicCamera getCamara() { return camara; }

    @Override public void resize(int w, int h) {
        stageMundo.getViewport().update(w, h, true);
        viewportUI.update(w, h, true);
        hud.resize(w, h);
        BrilloManager.redimensionar(w, h);
        camara.update();
    }

    @Override public void dispose() {
        if (disposed) return;
        disposed = true;
        stageMundo.dispose(); stageUI.dispose();
        if(hud!=null) hud.dispose();
        if(escenario!=null) escenario.dispose();
        AudioManager.getControler().stopMusic();
    }

    @Override public void show() {
        // Restaurar el multiplexer al volver del menú
        Gdx.input.setInputProcessor(inputMultiplexer);
        BrilloManager.redimensionar(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {
        // El menu de pausa dibuja el mundo detras; no resetear el viewport aca.
    }
}
