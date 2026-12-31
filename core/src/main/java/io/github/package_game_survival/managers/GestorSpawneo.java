package io.github.package_game_survival.managers;

import io.github.package_game_survival.pantallas.MyGame;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.mapas.Escenario;
import io.github.package_game_survival.entidades.objetos.*;
import io.github.package_game_survival.entidades.seres.animales.*;
import io.github.package_game_survival.entidades.seres.enemigos.*;

public class GestorSpawneo {

    private final Escenario escenario;
    private final float anchoMundo, altoMundo;
    private final Rectangle rectTest = new Rectangle();
    private final Vector2 posEncontrada = new Vector2();

    // Configuración
    private final int BASE_ENEMIGOS = 22;
    private final int EXTRA_ENEMIGOS_DIA = 8;
    private final int BASE_ITEMS = 4;
    private final int EXTRA_ITEMS_DIA = 2;
    private final int ANIMALES_DIA = 3;

    // Oleadas
    private final int OLEADAS = 5;
    private final float INTERVALO;

    private int enemigosPorOleada;
    private float timerNoche = 0f;
    private int oleadaActual = 0;
    private boolean eraDeNoche;

    public GestorSpawneo(Escenario escenario, float ancho, float alto) {
        this.escenario = escenario;
        this.anchoMundo = ancho;
        this.altoMundo = alto;
        this.INTERVALO = escenario.getGestorTiempo().getDuracionRealNoche() / OLEADAS;
        this.eraDeNoche = escenario.getGestorTiempo().esDeNoche();
        recalcularDificultad(escenario.getGestorTiempo().getDia());

        if(!eraDeNoche) iniciarDia(escenario.getGestorTiempo().getDia());
    }

    public void update(float delta) {
        if (escenario.getGestorTiempo().isEclipseFinal()) return;
        boolean esDeNoche = escenario.getGestorTiempo().esDeNoche();
        int dia = escenario.getGestorTiempo().getDia();
        float dt = delta * (MyGame.DEBUG_MODE && Gdx.input.isKeyPressed(Input.Keys.T) ? 50f : 1f);

        if(esDeNoche && !eraDeNoche) {
            recalcularDificultad(dia);
            timerNoche = 0f;
            oleadaActual = 0;
            spawnEnemigos(enemigosPorOleada);
            oleadaActual++;
        }

        if(esDeNoche) {
            if(oleadaActual < OLEADAS) {
                timerNoche += dt;
                if(timerNoche >= (oleadaActual * INTERVALO)) {
                    spawnEnemigos(enemigosPorOleada);
                    oleadaActual++;
                }
            }
        }

        if(!esDeNoche && eraDeNoche) {
            limpiarEnemigos();
            iniciarDia(dia);
        }
        eraDeNoche = esDeNoche;
    }

    private void iniciarDia(int dia) {
        Dificultad d = PerfilJugador.get().getUltimaDificultad();
        spawnItems(d.lootDiurno());
        spawnAnimales(ANIMALES_DIA);
    }

    private void recalcularDificultad(int dia) {
        int noches = Math.max(0, dia - 1);
        int extraTardia = dia >= 4 ? 10 + noches * 2 : 0;
        int total = BASE_ENEMIGOS + (EXTRA_ENEMIGOS_DIA * noches) + extraTardia;
        this.enemigosPorOleada = Math.max(1, total / OLEADAS);
    }

    private void spawnEnemigos(int n) {
        int dia = Math.max(1, escenario.getGestorTiempo().getDia());
        int noches = Math.max(0, dia - 1);
        int noche = Math.max(1, noches + 1);
        Dificultad d = PerfilJugador.get().getUltimaDificultad();
        boolean oleadaEspecial = d.vanguardiaEspecial() && (oleadaActual == 2 || oleadaActual == 4);
        for(int i=0; i<n; i++) {
            Vector2 pos = buscarPos(32, 40);
            if(pos != null) {
                Enemigo e = factoryEnemigo(pos.x, pos.y, dia, noche, oleadaEspecial && i < 2);
                aplicarSpdBase(e, d);
                e.escalarDificultad(noches);
                if (MathUtils.randomBoolean(d.chanceElite(noche))) e.marcarElite();
                e.agregarAlMundo(escenario);
                escenario.getEnemigos().add(e);
            }
        }
    }

    private void aplicarSpdBase(Enemigo e, Dificultad d) {
        if (e instanceof InvasorMago || e instanceof AcolitoDeEscarcha) e.setVelocidad(d.spdMagoN1());
        else if (e instanceof InvasorArquero) e.setVelocidad(d.spdArqueroN1());
        else if (e instanceof AcechadorLunar) e.setVelocidad(d.spdMeleeN1() + 20);
        else e.setVelocidad(d.spdMeleeN1());
    }

    private Enemigo factoryEnemigo(float x, float y, int dia, int noche, boolean vanguardia) {
        if (vanguardia) {
            if (noche >= 3 && MathUtils.randomBoolean()) return new AcolitoDeEscarcha(x, y);
            if (noche >= 2) return new AcechadorLunar(x, y);
        }
        int r = MathUtils.random(0, 100);
        if (noche >= 3 && r < 12) return new AcolitoDeEscarcha(x, y);
        if (noche >= 2 && r < 22) return new AcechadorLunar(x, y);
        if (dia >= 4) {
            if (r < 30) return new InvasorDeLaLuna(x, y);
            if (r < 55) return new InvasorArquero(x, y);
            return new InvasorMago(x, y);
        }
        if (r < 50) return new InvasorDeLaLuna(x, y);
        if (r < 78) return new InvasorArquero(x, y);
        return new InvasorMago(x, y);
    }

    private void spawnAnimales(int n) {
        for(int i=0; i<n; i++) {
            int tipo = MathUtils.random(0, 2);
            float w = (tipo==1)? 54 : (tipo==2? 42 : 32);
            float h = (tipo==1)? 42 : 32;
            Vector2 pos = buscarPos(w, h);
            if(pos != null) {
                Animal a = factoryAnimal(tipo, pos.x, pos.y);
                a.agregarAlMundo(escenario);
                escenario.getAnimales().add(a);
            }
        }
    }

    private Animal factoryAnimal(int tipo, float x, float y) {
        switch(tipo) {
            case 0: return new Vaca(x, y);
            case 1: return new Jabali(x, y);
            case 2: return new Oveja(x, y);
            default: return null;
        }
    }

    // --- AQUÍ ESTABA TU ERROR PROBABLEMENTE ---
    private void spawnItems(int n) {
        for(int i=0; i<n; i++) {
            Vector2 pos = buscarPos(32, 32);
            if(pos != null) {
                // SOLO Carne y Pocion. NADA MÁS.
                Dificultad d = PerfilJugador.get().getUltimaDificultad();
                Objeto o;
                if (d.sinCuraSueltaDiurna()) {
                    o = new Lana(pos.x, pos.y);
                } else {
                    o = MathUtils.randomBoolean(d.chancePocion())
                        ? new PocionDeAmatista(pos.x, pos.y)
                        : new Carne(pos.x, pos.y);
                }

                o.agregarAlMundo(escenario);
                escenario.getObjetos().add(o);
            }
        }
    }

    private void limpiarEnemigos() {
        for(Enemigo e : escenario.getEnemigos()) e.setQuemandose(true);
    }

    private Vector2 buscarPos(float w, float h) {
        float margen = 10f;
        rectTest.setWidth(w + margen);
        rectTest.setHeight(h + margen);
        int intentos = 0;
        while(intentos < 50) {
            intentos++;
            float x = MathUtils.random(50, anchoMundo-50);
            float y = MathUtils.random(50, altoMundo-50);
            rectTest.setPosition(x-margen/2, y-margen/2);

            boolean choca = escenario.colisionaConSolido(rectTest);
            if(!choca && escenario.getJugador() != null) {
                if(Vector2.dst(x, y, escenario.getJugador().getX(), escenario.getJugador().getY()) < 200) choca=true;
            }
            if(!choca) return posEncontrada.set(x, y);
        }
        return null;
    }
}
