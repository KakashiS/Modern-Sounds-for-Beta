package jockeyphilosopher.extended_sounds;

import jockeyphilosopher.extended_sounds.mixin.SoundManagerAccessor;
import paulscode.sound.SoundSystem;

import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ExtendedSoundsLoop {

    private static final float UNDERWATER_BASE_VOLUME = 0.3F;
    private static final float MINECART_BASE_VOLUME = 0.15F;
    private static final float FALL_WIND_TARGET_VOLUME = 0.3F;
    private static final float FALL_WIND_FADE_STEP = 0.02F;
    private static final float VOLUME_EPSILON = 0.0005F;
    private static final int MAX_MINECART_SOUNDS = 8;
    private static final int MINECART_STALE_TICKS = 4;

    private static float masterVolume = 1.0F;
    private static boolean menuOpen = false;
    private static int globalTickCounter = 0;

    private static URL underwaterUrl;
    private static boolean underwaterPlaying = false;
    private static boolean underwaterPausedByMenu = false;
    private static float underwaterLastVolume = -1.0F;
    private static Object underwaterOwner = null;

    private static URL minecartUrl;
    private static final Map<Integer, MinecartLoop> minecartLoops = new HashMap<>();

    private static URL fallWindUrl;
    private static boolean fallWindPlaying = false;
    private static boolean fallWindPausedByMenu = false;
    private static float fallWindFadeProgress = 0F;
    private static float fallWindLastVolume = -1.0F;
    private static Object fallWindOwner = null;

    private static final class MinecartLoop {
        final String sourceName;
        int lastTick;
        boolean pausedByMenu;
        float lastVolume = -1.0F;

        MinecartLoop(int entityId, int tick) {
            this.sourceName = "extended_sounds_minecart_" + entityId;
            this.lastTick = tick;
        }
    }

    public static void resetAll() {
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem != null) {
            if (underwaterPlaying) {
                soundSystem.stop("extended_sounds_underwater");
                soundSystem.removeSource("extended_sounds_underwater");
            }
            for (MinecartLoop state : minecartLoops.values()) {
                soundSystem.stop(state.sourceName);
                soundSystem.removeSource(state.sourceName);
            }
            if (fallWindPlaying) {
                soundSystem.stop("extended_sounds_fallwind");
                soundSystem.removeSource("extended_sounds_fallwind");
            }
        }

        underwaterPlaying = false;
        underwaterPausedByMenu = false;
        underwaterLastVolume = -1.0F;
        underwaterOwner = null;

        minecartLoops.clear();

        fallWindPlaying = false;
        fallWindPausedByMenu = false;
        fallWindFadeProgress = 0F;
        fallWindLastVolume = -1.0F;
        fallWindOwner = null;

        globalTickCounter = 0;
    }

    public static void init() {
        try {
            ClassLoader classLoader = ExtendedSoundsLoop.class.getClassLoader();
            String base = "assets/extended_sounds/stationapi/sounds/sound/";

            underwaterUrl = classLoader.getResource(base + "player/underwater_loop.ogg");
            minecartUrl = classLoader.getResource(base + "entity/minecart/minecart_rolling_loop.ogg");
            fallWindUrl = classLoader.getResource(base + "player/fall_wind_loop.ogg");

            preload(underwaterUrl, "underwater_loop.ogg");
            preload(minecartUrl, "minecart_rolling_loop.ogg");
            preload(fallWindUrl, "fall_wind_loop.ogg");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void preload(URL url, String codecHint) {
        if (url == null) return;
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem == null) return;
        soundSystem.loadSound(url, codecHint);
    }

    public static void globalTick(boolean menuOpenNow, float masterVolumeNow) {
        menuOpen = menuOpenNow;
        masterVolume = masterVolumeNow;
        if (!menuOpen) {
            globalTickCounter++;
        }

        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem == null) return;

        if (underwaterPlaying) {
            if (menuOpen && !underwaterPausedByMenu) {
                soundSystem.pause("extended_sounds_underwater");
                underwaterPausedByMenu = true;
            } else if (!menuOpen && underwaterPausedByMenu) {
                soundSystem.play("extended_sounds_underwater");
                underwaterPausedByMenu = false;
                underwaterLastVolume = -1.0F;
            }
            if (!menuOpen) {
                float vol = UNDERWATER_BASE_VOLUME * masterVolume;
                if (Math.abs(vol - underwaterLastVolume) > VOLUME_EPSILON) {
                    soundSystem.setVolume("extended_sounds_underwater", vol);
                    underwaterLastVolume = vol;
                }
            }
        }

        Iterator<MinecartLoop> it = minecartLoops.values().iterator();
        while (it.hasNext()) {
            MinecartLoop state = it.next();
            if (!menuOpen && (globalTickCounter - state.lastTick) > MINECART_STALE_TICKS) {
                soundSystem.stop(state.sourceName);
                soundSystem.removeSource(state.sourceName);
                it.remove();
                continue;
            }
            if (menuOpen && !state.pausedByMenu) {
                soundSystem.pause(state.sourceName);
                state.pausedByMenu = true;
            } else if (!menuOpen && state.pausedByMenu) {
                soundSystem.play(state.sourceName);
                state.pausedByMenu = false;
                state.lastVolume = -1.0F;
            }
            if (!menuOpen) {
                float vol = MINECART_BASE_VOLUME * masterVolume;
                if (Math.abs(vol - state.lastVolume) > VOLUME_EPSILON) {
                    soundSystem.setVolume(state.sourceName, vol);
                    state.lastVolume = vol;
                }
            }
        }

        if (fallWindPlaying) {
            if (menuOpen && !fallWindPausedByMenu) {
                soundSystem.pause("extended_sounds_fallwind");
                fallWindPausedByMenu = true;
            } else if (!menuOpen && fallWindPausedByMenu) {
                soundSystem.play("extended_sounds_fallwind");
                fallWindPausedByMenu = false;
                fallWindLastVolume = -1.0F;
            }
            if (!menuOpen) {
                float vol = fallWindFadeProgress * masterVolume;
                if (Math.abs(vol - fallWindLastVolume) > VOLUME_EPSILON) {
                    soundSystem.setVolume("extended_sounds_fallwind", vol);
                    fallWindLastVolume = vol;
                }
            }
        }
    }

    public static void startUnderwater(Object owner) {
        if (underwaterPlaying || underwaterUrl == null) return;
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem == null) return;
        float vol = UNDERWATER_BASE_VOLUME * masterVolume;
        soundSystem.newSource(false, "extended_sounds_underwater", underwaterUrl, "underwater_loop.ogg", true, 0f, 0f, 0f, 0, 0f);
        soundSystem.setVolume("extended_sounds_underwater", vol);
        underwaterLastVolume = vol;
        if (!menuOpen) {
            soundSystem.play("extended_sounds_underwater");
            underwaterPausedByMenu = false;
        } else {
            underwaterPausedByMenu = true;
        }
        underwaterPlaying = true;
        underwaterOwner = owner;
    }

    public static void stopUnderwater() {
        if (!underwaterPlaying) return;
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem != null) {
            soundSystem.stop("extended_sounds_underwater");
            soundSystem.removeSource("extended_sounds_underwater");
        }
        underwaterPlaying = false;
        underwaterPausedByMenu = false;
        underwaterLastVolume = -1.0F;
        underwaterOwner = null;
    }

    public static void stopUnderwaterIfNotOwner(Object current) {
        if (underwaterPlaying && underwaterOwner != current) {
            stopUnderwater();
        }
    }

    public static void startMinecart(int entityId, float x, float y, float z) {
        MinecartLoop existing = minecartLoops.get(entityId);
        if (existing != null) {
            existing.lastTick = globalTickCounter;
            SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
            if (soundSystem != null) {
                soundSystem.setPosition(existing.sourceName, x, y, z);
            }
            return;
        }
        if (minecartUrl == null || minecartLoops.size() >= MAX_MINECART_SOUNDS) return;
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem == null) return;

        MinecartLoop state = new MinecartLoop(entityId, globalTickCounter);
        float vol = MINECART_BASE_VOLUME * masterVolume;
        soundSystem.newSource(false, state.sourceName, minecartUrl, "minecart_rolling_loop.ogg", true, x, y, z, 2, 16f);
        soundSystem.setVolume(state.sourceName, vol);
        state.lastVolume = vol;
        if (!menuOpen) {
            soundSystem.play(state.sourceName);
            state.pausedByMenu = false;
        } else {
            state.pausedByMenu = true;
        }
        minecartLoops.put(entityId, state);
    }

    public static void updateMinecartPosition(int entityId, float x, float y, float z) {
        MinecartLoop state = minecartLoops.get(entityId);
        if (state == null) {
            startMinecart(entityId, x, y, z);
            return;
        }
        state.lastTick = globalTickCounter;
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem != null) {
            soundSystem.setPosition(state.sourceName, x, y, z);
        }
    }

    public static void stopMinecart(int entityId) {
        MinecartLoop state = minecartLoops.remove(entityId);
        if (state == null) return;
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem != null) {
            soundSystem.stop(state.sourceName);
            soundSystem.removeSource(state.sourceName);
        }
    }

    public static void startFallWind(Object owner) {
        if (fallWindPlaying || fallWindUrl == null) return;
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem == null) return;
        soundSystem.newSource(false, "extended_sounds_fallwind", fallWindUrl, "fall_wind_loop.ogg", true, 0f, 0f, 0f, 0, 0f);
        fallWindFadeProgress = 0F;
        fallWindLastVolume = 0F;
        soundSystem.setVolume("extended_sounds_fallwind", 0F);
        if (!menuOpen) {
            soundSystem.play("extended_sounds_fallwind");
            fallWindPausedByMenu = false;
        } else {
            fallWindPausedByMenu = true;
        }
        fallWindPlaying = true;
        fallWindOwner = owner;
    }

    public static void tickFallWindFade() {
        if (menuOpen || !fallWindPlaying || fallWindFadeProgress >= FALL_WIND_TARGET_VOLUME) return;
        fallWindFadeProgress = Math.min(FALL_WIND_TARGET_VOLUME, fallWindFadeProgress + FALL_WIND_FADE_STEP);
    }

    public static void stopFallWind() {
        if (!fallWindPlaying) return;
        SoundSystem soundSystem = SoundManagerAccessor.extended_sounds$getSoundSystem();
        if (soundSystem != null) {
            soundSystem.stop("extended_sounds_fallwind");
            soundSystem.removeSource("extended_sounds_fallwind");
        }
        fallWindPlaying = false;
        fallWindPausedByMenu = false;
        fallWindFadeProgress = 0F;
        fallWindLastVolume = -1.0F;
        fallWindOwner = null;
    }

    public static void stopFallWindIfNotOwner(Object current) {
        if (fallWindPlaying && fallWindOwner != current) {
            stopFallWind();
        }
    }
}