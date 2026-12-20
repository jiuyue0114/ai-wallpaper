package com.doubao.aiwall;

import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

/** v1.0 结构：四段视频，循环静音，直接挂壁纸 Surface，不做任何额外处理。 */
public class Wallpaper extends WallpaperService {

    static final String PREF = "aiwall";
    static final String KEY_HOME = "video_home";
    static final int COUNT = 4;

    static EngineImpl sLive;

    static void reload() {
        EngineImpl e = sLive;
        if (e != null) e.restart();
    }

    @Override
    public Engine onCreateEngine() {
        return new EngineImpl();
    }

    class EngineImpl extends Engine {
        private MediaPlayer mp;
        private boolean visible = true;
        private int playing = 0;

        @Override
        public void onSurfaceCreated(SurfaceHolder sh) {
            super.onSurfaceCreated(sh);
            sLive = this;
            visible = true;
            play();
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder sh) {
            if (sLive == this) sLive = null;
            stop();
            super.onSurfaceDestroyed(sh);
        }

        @Override
        public void onVisibilityChanged(boolean v) {
            visible = v;
            if (!v) {
                try { if (mp != null && mp.isPlaying()) mp.pause(); } catch (Throwable ignored) {}
            } else if (mp != null) {
                try { if (!mp.isPlaying()) mp.start(); } catch (Throwable ignored) {}
            } else {
                play();
            }
        }

        void restart() {
            stop();
            play();
        }

        private int picked() {
            SharedPreferences sp = getSharedPreferences(PREF, MODE_PRIVATE);
            int v = sp.getInt(KEY_HOME, 1);
            return (v < 1 || v > COUNT) ? 1 : v;
        }

        private void play() {
            int v = picked();
            if (mp != null && playing == v) return;
            stop();
            playing = v;
            try {
                SurfaceHolder sh = getSurfaceHolder();
                if (sh == null || sh.getSurface() == null || !sh.getSurface().isValid()) return;
                AssetFileDescriptor afd = getAssets().openFd(String.format("w%02d.mp4", v));
                mp = new MediaPlayer();
                mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                afd.close();
                mp.setSurface(sh.getSurface());
                mp.setLooping(true);
                mp.setVolume(0f, 0f);
                try { mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING); } catch (Throwable ignored) {}
                mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                    @Override public void onPrepared(MediaPlayer m) {
                        if (visible) {
                            try { m.start(); } catch (Throwable ignored) {}
                        }
                    }
                });
                mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                    @Override public boolean onError(MediaPlayer m, int what, int extra) { return true; }
                });
                mp.prepareAsync();
            } catch (Throwable t) {
                mp = null;
            }
        }

        private void stop() {
            if (mp != null) {
                try { mp.stop(); } catch (Throwable ignored) {}
                try { mp.release(); } catch (Throwable ignored) {}
                mp = null;
            }
            playing = 0;
        }

        @Override
        public void onDestroy() {
            stop();
            super.onDestroy();
        }
    }
}
