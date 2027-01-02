package io.github.package_game_survival.managers;

import com.badlogic.gdx.Gdx;

public final class PathManager {
    private PathManager(){}

    /** true solo si la ruta está definida y el archivo existe dentro de assets/. */
    public static boolean existe(String path) {
        if (path == null || path.isEmpty()) return false;
        try {
            return Gdx.files.internal(path).exists();
        } catch (Exception e) {
            return false;
        }
    }

    public static final String PLACE_BLOCK_SOUND = "sounds/place_block.mp3";
    public static final String GRAB_OBJECT_SOUND = "sounds/grab_object.mp3";
    public static final String HIT_SOUND = "sounds/hit.mp3";
    public static final String CONSUMIR_SOUND = "sounds/consumir.mp3";
    public static final String VIENTO_SOUND = "sounds/sonidoViento.mp3";

    public static final String GAME_MUSIC = "sounds/musica.mp3";
    public static final String MENU_MUSIC = "sounds/MenuTheme.mp3";

    public static final String PLAYER_TEXTURE = "sprites/jugador.png";
    public static final String BLOCK_TEXTURE = "sprites/block.png";
    public static final String POCION_TEXTURE = "sprites/pocionAmatista.png";
    public static final String ENEMIGO_TEXTURE = "sprites/enemigo.png";
    public static final String GAME_BACKGROUND_TEXTURE = "sprites/fondoJuego.png";
    public static final String MENU_BACKGROUND_TEXTURE = "sprites/background.png";
    public static final String CARNE_TEXTURE = "sprites/carne.png";
    public static final String LANA_TEXTURE = "sprites/lana.png";
    public static final String CARNE_PODRIDA_TEXTURE = "sprites/carnePodrida.png";
    public static final String PALO_TEXTURE = "sprites/palo.png";
    public static final String AGUA_TEXTURE = "sprites/agua.png";
    public static final String PIEDRA_TEXTURE = "sprites/piedra.png";
    public static final String VACA_TEXTURE = "sprites/vaca.png";
    public static final String JABALI_TEXTURE = "sprites/jabali.png";
    public static final String HOGUERA_TEXTURE = "sprites/hoguera.png";


    public static final String BACKGROUND = "skins/background.json";
    public static final String LABEL = "skins/label.json";
    public static final String TEXT_BUTTON = "skins/TextButton.json";
    public static final String TOOLTIP = "skins/toolTip.json";
    public static final String CHECK_BOX = "skins/checkBox.json";
    public static final String PROGRESS_BAR_SKIN = "skins/progressBar.json";
    public static final String PROGRESS_BAR_SKIN_VIDA = "skins/progressBarVida.json";

    public static final String PROGRESS_BAR_ATLAS = "skins/progressBar.atlas";
    public static final String PLAYER_ATLAS = "sprites/jugador.atlas";
    public static final String ENEMIGO_ATLAS = "sprites/enemigo.atlas";
    public static final String ENEMIGO_MAGO_ATLAS = "sprites/enemigoMago.atlas";
    public static final String ENEMIGO_ARQUERO_ATLAS = "sprites/enemigoArquero.atlas";
    public static final String CAZADOR_ATLAS = "sprites/cazador.atlas";
    public static final String CLICK_ANIMATION = "atlas/click.atlas";
    public static final String ARANAZO_ANIMATION = "atlas/aranazo.atlas";
    public static final String HOGUERA_ATLAS = "atlas/hoguera.atlas";
    public static final String TORNADO_ATLAS = "atlas/tornado.atlas";

    public static final String VACA_TEXTURE_ATLAS = "sprites/vaca.png";
    public static final String JABALI_TEXTURE_ATLAS = "sprites/jabali.png";
    public static final String OVEJA_TEXTURE_ATLAS = "sprites/oveja.png";
    public static final String CAMA_TEXTURE = "sprites/cama.png";
    public static final String CAZADOR_TEXTURE = "sprites/cazadorIdle.png";
    public static final String GUERRERO_TEXTURE = "sprites/GuerreroIdle.png";

    public static final String MAPA_BOSQUE = "mapas/bosque/tilemap_bosqueGrande.tmx";

    // ------------------------------------------------------------------
    // SLOTS OPCIONALES (rework futuro). "" = sin asignar.
    // Al asignar una ruta existente, Assets la carga y reemplaza el render procedural.
    // ------------------------------------------------------------------
    public static final String FLECHA_TEXTURE = "sprites/flecha.png"; // apunta a la derecha
    public static final String ORBE_MAGICO_TEXTURE = "";
    public static final String PROYECTIL_HIELO_TEXTURE = ""; // apunta a la derecha
    public static final String ORBE_XP_TEXTURE = "";
    public static final String CUCHILLA_LUNAR_TEXTURE = "";
    public static final String ZONA_FUEGO_TEXTURE = "";
    public static final String JEFE_ATLAS = "";              // si está vacío usa ENEMIGO_ATLAS teñido
    public static final String JEFE_MUSIC = "";

    public static final String ATAQUE_SOUND = "";
    public static final String DASH_SOUND = "";
    public static final String PARRY_SOUND = "";
    public static final String DISPARO_SOUND = "";
    public static final String EXPLOSION_SOUND = "";
    public static final String CLICK_SOUND = "";
    public static final String XP_SOUND = "";
    public static final String LEVEL_UP_SOUND = "";
    public static final String JEFE_SOUND = "";
    public static final String IMPACTO_GLACIAL_SOUND = "";

    public static final String GIRO_FUEGO_ATLAS = "";
    public static final String ESTOCADA_ATLAS = "";
    public static final String ICONO_DASH = "icons/habilidades/dash.jpg";
    public static final String ICONO_PARRY = "icons/habilidades/parry.jpeg";
    public static final String ICONO_GIRO_FUEGO = "icons/habilidades/giroDeFuego.jpeg";
    public static final String ICONO_ESTOCADA = "icons/habilidades/estocada.jpeg";
    public static final String ICONO_HP = "icons/iconos/hp.jpg";
    public static final String ICONO_XP = "icons/iconos/xp_nivel.jpg";
    public static final String ICONO_DMG = "icons/iconos/dmg.jpg";
    public static final String ICONO_SPD = "icons/iconos/spd.jpg";
    public static final String ICONO_RNG = "icons/iconos/rng_rango.jpg";
    public static final String ICONO_AREA = "icons/iconos/area.jpg";
    public static final String ICONO_CD = "icons/iconos/cd_cooldown.jpg";
    public static final String ICONO_COMBO = "icons/iconos/combo.jpg";
    public static final String ACECHADOR_ATLAS = "";
    public static final String ACOLITO_ATLAS = "";
    public static final String JEFE_DESATADO_ATLAS = "";
    public static final String METEORITO_TEXTURE = "";
    public static final String BALDOSA_HIELO_TEXTURE = "";
    public static final String ONDA_SISMICA_TEXTURE = "";
    public static final String GIRO_FUEGO_SOUND = "";
    public static final String ESTOCADA_SOUND = "";
    public static final String METEORITO_SOUND = "";
    public static final String REVIVIR_JEFE_SOUND = "";

    public static final String BRILLO_FRAG = "shaders/brillo.frag";
    public static final String BRILLO_VERT = "shaders/brillo.vert";
}
