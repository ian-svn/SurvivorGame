package io.github.package_game_survival.managers.Audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import io.github.package_game_survival.managers.PathManager;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AudioControler implements AudioService {

    private static final String TAG = "Audio";

    private final Map<String, Sound> sounds = new HashMap<>();
    private final Map<String, Music> musics = new HashMap<>();
    private final Set<String> faltantes = new HashSet<>();
    private Music currentMusic;
    private float volumenMusica = 0.25f;
    private float volumenEfectos = 0.80f;
    private final Map<String, Long> loopsActivos = new HashMap<>();

    private boolean disponible(String id, String filePath) {
        if (id == null) return false;
        if (filePath == null || filePath.isEmpty()) return false; // slot opcional sin asignar
        if (faltantes.contains(filePath)) return false;
        if (!PathManager.existe(filePath)) {
            faltantes.add(filePath);
            Gdx.app.log(TAG, "WARNING: audio no encontrado, se omite: " + filePath);
            return false;
        }
        return true;
    }

    public void loadSound(String id, String filePath) {
        if (id == null || sounds.containsKey(id) || !disponible(id, filePath)) return;
        try {
            sounds.put(id, Gdx.audio.newSound(Gdx.files.internal(filePath)));
        } catch (Exception e) {
            faltantes.add(filePath);
            Gdx.app.log(TAG, "WARNING: no se pudo cargar " + filePath + ": " + e.getMessage());
        }
    }

    public void loadMusic(String id, String filePath) {
        if (id == null || musics.containsKey(id) || !disponible(id, filePath)) return;
        try {
            musics.put(id, Gdx.audio.newMusic(Gdx.files.internal(filePath)));
        } catch (Exception e) {
            faltantes.add(filePath);
            Gdx.app.log(TAG, "WARNING: no se pudo cargar " + filePath + ": " + e.getMessage());
        }
    }

    @Override
    public void playSound(String soundId) {
        Sound sound = sounds.get(soundId);
        if (sound != null) {
            sound.play(volumenEfectos);
        }
    }

    @Override
    public void playMusic(String musicId, boolean looping) {
        if (currentMusic != null) {
            currentMusic.stop();
        }
        currentMusic = musics.get(musicId);
        if (currentMusic != null) {
            currentMusic.setLooping(looping);
            currentMusic.setVolume(volumenMusica);
            currentMusic.play();
        }
    }

    public void stopSound(String nombre) {
        Sound sonido = sounds.get(nombre);
        if (sonido != null) {
            sonido.stop();
        }
        loopsActivos.remove(nombre);
    }

    public long loopSound(String nombre) {
        Sound sonido = sounds.get(nombre);
        if (sonido != null) {
            long id = sonido.loop(volumenEfectos);
            loopsActivos.put(nombre, id);
            return id;
        }
        return -1;
    }

    public void dispose() {
        for (Sound sound : sounds.values()) sound.dispose();
        for (Music music : musics.values()) music.dispose();
        sounds.clear();
        musics.clear();
        loopsActivos.clear();
        currentMusic = null;
    }

    /** Cambia de pista. Si falta el archivo usa la música del menú; si tampoco existe, queda en silencio. */
    public void changeMusic(String musicId, String filePath, boolean looping) {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic = null;
        }
        loadMusic(musicId, filePath);
        if (!musics.containsKey(musicId)) {
            loadMusic("menuMusic", PathManager.MENU_MUSIC);
            playMusic("menuMusic", looping);
            return;
        }
        playMusic(musicId, looping);
    }

    @Override
    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
        }
    }

    @Override
    public void setVolume(float volume) {
        setVolumenMusica(volume);
    }

    public float getVolumenMusica() { return volumenMusica; }
    public float getVolumenEfectos() { return volumenEfectos; }

    public void setVolumenMusica(float volume) {
        volumenMusica = MathUtils.clamp(volume, 0f, 1f);
        if (currentMusic != null) currentMusic.setVolume(volumenMusica);
    }

    public void setVolumenEfectos(float volume) {
        volumenEfectos = MathUtils.clamp(volume, 0f, 1f);
        for (Map.Entry<String, Long> e : loopsActivos.entrySet()) {
            Sound s = sounds.get(e.getKey());
            if (s != null) s.setVolume(e.getValue(), volumenEfectos);
        }
    }
}
