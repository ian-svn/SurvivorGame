package io.github.package_game_survival.algoritmos;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.Arrays;

/** Campo de flujo compartido por todos los enemigos, calculado con BFS desde la celda del jugador. */
public class FlowField {

    private static final float INTERVALO_RECALCULO = 0.25f;
    private static final int INFINITO = Integer.MAX_VALUE;
    private static final int[] DX = {1, -1, 0, 0, 1, 1, -1, -1};
    private static final int[] DY = {0, 0, 1, -1, 1, -1, 1, -1};
    private static final float DIAG = 0.70710677f;

    private final boolean[][] grilla;
    private final int ancho, alto, tamCelda;
    private final int[] distancia;
    private final int[] cola;
    private final float[] dirX;
    private final float[] dirY;

    private int objetivoX = -1, objetivoY = -1;
    private float timer = 0f;

    public FlowField(boolean[][] grillaSolidos, int tamCelda) {
        this.grilla = grillaSolidos;
        this.tamCelda = tamCelda;
        this.ancho = grillaSolidos.length;
        this.alto = ancho > 0 ? grillaSolidos[0].length : 0;
        int total = ancho * alto;
        distancia = new int[total];
        cola = new int[total];
        dirX = new float[total];
        dirY = new float[total];
        Arrays.fill(distancia, INFINITO);
    }

    /** Recalcula solo si el objetivo cambió de celda o pasó el intervalo. */
    public void update(float delta, float x, float y) {
        if (distancia.length == 0) return;
        timer += delta;
        int cx = celdaX(x), cy = celdaY(y);
        if (cx != objetivoX || cy != objetivoY || timer >= INTERVALO_RECALCULO) {
            recalcular(cx, cy);
        }
    }

    private int celdaX(float x) { return MathUtils.clamp(MathUtils.floor(x / tamCelda), 0, ancho - 1); }
    private int celdaY(float y) { return MathUtils.clamp(MathUtils.floor(y / tamCelda), 0, alto - 1); }

    private boolean libre(int x, int y) {
        return x >= 0 && y >= 0 && x < ancho && y < alto && !grilla[x][y];
    }

    private boolean pasoValido(int x, int y, int d) {
        int nx = x + DX[d], ny = y + DY[d];
        if (!libre(nx, ny)) return false;
        // Evita cortar esquinas en diagonal.
        return d < 4 || (libre(nx, y) && libre(x, ny));
    }

    private void recalcular(int cx, int cy) {
        objetivoX = cx;
        objetivoY = cy;
        timer = 0f;
        Arrays.fill(distancia, INFINITO);

        int inicio = 0, fin = 0;
        int origen = cx * alto + cy;
        distancia[origen] = 0;
        cola[fin++] = origen;

        while (inicio < fin) {
            int actual = cola[inicio++];
            int x = actual / alto, y = actual % alto;
            for (int d = 0; d < 8; d++) {
                if (!pasoValido(x, y, d)) continue;
                int vecino = (x + DX[d]) * alto + (y + DY[d]);
                if (distancia[vecino] != INFINITO) continue;
                distancia[vecino] = distancia[actual] + 1;
                cola[fin++] = vecino;
            }
        }

        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                int i = x * alto + y;
                dirX[i] = 0f;
                dirY[i] = 0f;
                int mejor = distancia[i];
                int mejorDir = -1;
                for (int d = 0; d < 8; d++) {
                    int nx = x + DX[d], ny = y + DY[d];
                    if (nx < 0 || ny < 0 || nx >= ancho || ny >= alto) continue;
                    int vecino = nx * alto + ny;
                    if (vecino != origen && !pasoValido(x, y, d)) continue;
                    if (d >= 4 && !(libre(nx, y) && libre(x, ny))) continue;
                    if (distancia[vecino] < mejor) {
                        mejor = distancia[vecino];
                        mejorDir = d;
                    }
                }
                if (mejorDir >= 0) {
                    float escala = mejorDir < 4 ? 1f : DIAG;
                    dirX[i] = DX[mejorDir] * escala;
                    dirY[i] = DY[mejorDir] * escala;
                }
            }
        }
    }

    /** Escribe en {@code out} la dirección de la celda. Devuelve (0,0) si no hay camino o ya está en destino. */
    public Vector2 getDireccion(float x, float y, Vector2 out) {
        if (distancia.length == 0) return out.setZero();
        int i = celdaX(x) * alto + celdaY(y);
        return out.set(dirX[i], dirY[i]);
    }

    public boolean esAlcanzable(float x, float y) {
        return distancia.length > 0 && distancia[celdaX(x) * alto + celdaY(y)] != INFINITO;
    }

    public int getTamCelda() { return tamCelda; }
}
