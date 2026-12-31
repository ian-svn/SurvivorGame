package io.github.package_game_survival.entidades.mapas;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import io.github.package_game_survival.managers.PathManager;

public class Mapa {
    public static final int TAM_TILE = 32;

    private TiledMap mapa;
    private OrthogonalTiledMapRenderer renderer;

    private int tilesAncho, tilesAlto;
    private boolean[][] grillaSolidos;

    public Mapa() {
        mapa = new TmxMapLoader().load(PathManager.MAPA_BOSQUE);
        renderer = new OrthogonalTiledMapRenderer(mapa, 1f); // escala = 1
        generarGrillaSolidos();
    }

    private void generarGrillaSolidos() {
        tilesAncho = mapa.getProperties().get("width", 0, Integer.class);
        tilesAlto = mapa.getProperties().get("height", 0, Integer.class);
        grillaSolidos = new boolean[tilesAncho][tilesAlto];

        for (MapLayer layer : mapa.getLayers()) {
            if (!(layer instanceof TiledMapTileLayer tileLayer)) continue;
            for (int x = 0; x < Math.min(tilesAncho, tileLayer.getWidth()); x++) {
                for (int y = 0; y < Math.min(tilesAlto, tileLayer.getHeight()); y++) {
                    TiledMapTileLayer.Cell cell = tileLayer.getCell(x, y);
                    if (cell == null || cell.getTile() == null) continue;
                    MapProperties props = cell.getTile().getProperties();
                    boolean esHoguera = props.get("bloqueAnimado", false, Boolean.class)
                        && "hoguera".equals(props.get("nombre", String.class));
                    if (!esHoguera && !props.get("transitable", true, Boolean.class)) {
                        grillaSolidos[x][y] = true;
                    }
                }
            }
        }
    }

    /** Chequea únicamente las celdas que intersecta el rectángulo. Fuera del mapa cuenta como sólido. */
    public boolean colisionaConSolido(Rectangle rect) {
        if (rect.x < 0 || rect.y < 0
            || rect.x + rect.width > tilesAncho * TAM_TILE
            || rect.y + rect.height > tilesAlto * TAM_TILE) return true;

        int x0 = MathUtils.floor(rect.x / TAM_TILE);
        int y0 = MathUtils.floor(rect.y / TAM_TILE);
        int x1 = Math.min(tilesAncho - 1, Math.max(x0, MathUtils.ceil((rect.x + rect.width) / TAM_TILE) - 1));
        int y1 = Math.min(tilesAlto - 1, Math.max(y0, MathUtils.ceil((rect.y + rect.height) / TAM_TILE) - 1));

        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                if (grillaSolidos[x][y]) return true;
            }
        }
        return false;
    }

    public void render(OrthographicCamera camara) {
        renderer.setView(camara);
        renderer.render();
    }

    public void dispose() {
        mapa.dispose();
        renderer.dispose();
    }

    public boolean[][] getGrillaSolidos() { return grillaSolidos; }
    public float getAnchoPixeles() { return tilesAncho * TAM_TILE; }
    public float getAltoPixeles() { return tilesAlto * TAM_TILE; }
    public TiledMap getMapa() { return mapa; }
    public OrthogonalTiledMapRenderer getRenderer() { return renderer; }
}
