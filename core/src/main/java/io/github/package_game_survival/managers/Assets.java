package io.github.package_game_survival.managers;

import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.Audio.AudioControler;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class Assets {
    private static final String TAG = "Assets";
    private static final AssetManager manager = new AssetManager();
    private static Texture texturaRespaldo;

    private static final String[] TEXTURAS = {
        PathManager.PLAYER_TEXTURE, PathManager.BLOCK_TEXTURE, PathManager.GAME_BACKGROUND_TEXTURE,
        PathManager.MENU_BACKGROUND_TEXTURE, PathManager.POCION_TEXTURE, PathManager.ENEMIGO_TEXTURE,
        PathManager.PALO_TEXTURE, PathManager.AGUA_TEXTURE, PathManager.CARNE_TEXTURE,
        PathManager.CARNE_PODRIDA_TEXTURE, PathManager.PIEDRA_TEXTURE, PathManager.CAMA_TEXTURE,
        PathManager.HOGUERA_TEXTURE, PathManager.LANA_TEXTURE, PathManager.CAZADOR_TEXTURE,
        PathManager.GUERRERO_TEXTURE, PathManager.VACA_TEXTURE_ATLAS, PathManager.JABALI_TEXTURE_ATLAS,
        PathManager.OVEJA_TEXTURE_ATLAS
    };

    private static final String[] SKINS = {
        PathManager.BACKGROUND, PathManager.LABEL, PathManager.TEXT_BUTTON, PathManager.TOOLTIP,
        PathManager.CHECK_BOX, PathManager.PROGRESS_BAR_SKIN, PathManager.PROGRESS_BAR_SKIN_VIDA
    };

    private static final String[] ATLAS = {
        PathManager.PROGRESS_BAR_ATLAS, PathManager.PLAYER_ATLAS, PathManager.ENEMIGO_ATLAS,
        PathManager.ENEMIGO_MAGO_ATLAS, PathManager.ENEMIGO_ARQUERO_ATLAS, PathManager.CLICK_ANIMATION,
        PathManager.CAZADOR_ATLAS, PathManager.ARANAZO_ANIMATION, PathManager.HOGUERA_ATLAS,
        PathManager.TORNADO_ATLAS
    };

    private static final String[] TEXTURAS_OPCIONALES = {
        PathManager.FLECHA_TEXTURE, PathManager.ORBE_MAGICO_TEXTURE, PathManager.PROYECTIL_HIELO_TEXTURE,
        PathManager.ORBE_XP_TEXTURE, PathManager.CUCHILLA_LUNAR_TEXTURE, PathManager.ZONA_FUEGO_TEXTURE,
        PathManager.METEORITO_TEXTURE, PathManager.BALDOSA_HIELO_TEXTURE, PathManager.ONDA_SISMICA_TEXTURE,
        PathManager.ICONO_DASH, PathManager.ICONO_PARRY, PathManager.ICONO_GIRO_FUEGO, PathManager.ICONO_ESTOCADA,
        PathManager.ICONO_HP, PathManager.ICONO_XP, PathManager.ICONO_DMG, PathManager.ICONO_SPD,
        PathManager.ICONO_RNG, PathManager.ICONO_AREA, PathManager.ICONO_CD, PathManager.ICONO_COMBO
    };
    private static final ObjectMap<String, TextureRegion> regionesOpcionales = new ObjectMap<>();

    /** El mapa lo carga Mapa en cada partida. */
    public static void load() {
        for (String p : TEXTURAS_OPCIONALES) if (!p.isEmpty()) cargar(p, Texture.class);
        if (!PathManager.JEFE_ATLAS.isEmpty()) cargar(PathManager.JEFE_ATLAS, TextureAtlas.class);
        cargarSonidos();
        for (String p : TEXTURAS) cargar(p, Texture.class);
        for (String p : SKINS) cargar(p, Skin.class);
        for (String p : ATLAS) cargar(p, TextureAtlas.class);
    }

    private static void cargarSonidos() {
        AudioControler audio = AudioManager.getControler();
        audio.loadSound("ataque", PathManager.ATAQUE_SOUND);
        audio.loadSound("dash", PathManager.DASH_SOUND);
        audio.loadSound("parry", PathManager.PARRY_SOUND);
        audio.loadSound("disparo", PathManager.DISPARO_SOUND);
        audio.loadSound("explosion", PathManager.EXPLOSION_SOUND);
        audio.loadSound("click", PathManager.CLICK_SOUND);
        audio.loadSound("xp", PathManager.XP_SOUND);
        audio.loadSound("levelup", PathManager.LEVEL_UP_SOUND);
        audio.loadSound("jefe", PathManager.JEFE_SOUND);
        audio.loadSound("impactoGlacial", PathManager.IMPACTO_GLACIAL_SOUND);
        audio.loadSound("giroFuego", PathManager.GIRO_FUEGO_SOUND);
        audio.loadSound("estocada", PathManager.ESTOCADA_SOUND);
        audio.loadSound("meteorito", PathManager.METEORITO_SOUND);
        audio.loadSound("revivirJefe", PathManager.REVIVIR_JEFE_SOUND);
        if (!PathManager.GIRO_FUEGO_ATLAS.isEmpty()) cargar(PathManager.GIRO_FUEGO_ATLAS, TextureAtlas.class);
        if (!PathManager.ESTOCADA_ATLAS.isEmpty()) cargar(PathManager.ESTOCADA_ATLAS, TextureAtlas.class);
        if (!PathManager.ACECHADOR_ATLAS.isEmpty()) cargar(PathManager.ACECHADOR_ATLAS, TextureAtlas.class);
        if (!PathManager.ACOLITO_ATLAS.isEmpty()) cargar(PathManager.ACOLITO_ATLAS, TextureAtlas.class);
        if (!PathManager.JEFE_DESATADO_ATLAS.isEmpty()) cargar(PathManager.JEFE_DESATADO_ATLAS, TextureAtlas.class);
    }

    /** Región de un slot opcional, o null si no está asignado (se usa el render procedural). */
    public static TextureRegion getRegionOpcional(String path) {
        if (!estaCargado(path)) return null;
        TextureRegion region = regionesOpcionales.get(path);
        if (region == null) {
            region = new TextureRegion(manager.get(path, Texture.class));
            regionesOpcionales.put(path, region);
        }
        return region;
    }

    private static <T> void cargar(String path, Class<T> tipo) {
        if (!PathManager.existe(path)) {
            Gdx.app.log(TAG, "WARNING: asset no encontrado, se omite: " + path);
            return;
        }
        if (manager.contains(path)) return;
        try {
            manager.load(path, tipo);
        } catch (Exception e) {
            Gdx.app.log(TAG, "WARNING: no se pudo cargar " + path + ": " + e.getMessage());
        }
    }

    private static final String[] ATLAS_PIXEL_ART = {
        PathManager.PLAYER_ATLAS, PathManager.CAZADOR_ATLAS, PathManager.ENEMIGO_ATLAS,
        PathManager.ENEMIGO_MAGO_ATLAS, PathManager.ENEMIGO_ARQUERO_ATLAS,
        PathManager.HOGUERA_ATLAS, PathManager.TORNADO_ATLAS, PathManager.JEFE_ATLAS
    };
    private static boolean filtrosAplicados = false;

    public static boolean update() {
        boolean listo = manager.update();
        if (listo && !filtrosAplicados) {
            filtrosAplicados = true;
            for (String p : ATLAS_PIXEL_ART) aplicarFiltroNearest(p);
        }
        return listo;
    }

    private static void aplicarFiltroNearest(String path) {
        TextureAtlas atlas = get(path, TextureAtlas.class);
        if (atlas == null) return;
        for (Texture t : atlas.getTextures()) {
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
    }

    public static float getProgress() {
        return manager.getProgress();
    }

    public static boolean estaCargado(String path) {
        return path != null && !path.isEmpty() && manager.isLoaded(path);
    }

    /** Devuelve el asset. Si falta una textura entrega una de respaldo; para otros tipos, null. */
    public static <T> T get(String path, Class<T> type) {
        if (estaCargado(path)) return manager.get(path, type);
        if (type == Texture.class) return type.cast(getTexturaRespaldo());
        return null;
    }

    private static Texture getTexturaRespaldo() {
        if (texturaRespaldo == null) {
            Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
            pm.setColor(0.25f, 0.25f, 0.3f, 1f);
            pm.fill();
            texturaRespaldo = new Texture(pm);
            pm.dispose();
        }
        return texturaRespaldo;
    }

    public static void dispose() {
        regionesOpcionales.clear();
        manager.dispose();
        if (texturaRespaldo != null) {
            texturaRespaldo.dispose();
            texturaRespaldo = null;
        }
    }

    public static AssetManager getManager() {
        return manager;
    }
}
