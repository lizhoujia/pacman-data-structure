package view;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.*;

/**
 * 背景音乐和音效。音效直接用公式算出波形，不需要音频文件。
 * 声音放在单独的线程里播放，不会卡住画面；电脑没有声卡时自动静音。
 */
public class SoundPlayer {
    private static final float RATE = 44100f;
    private static final String MUSIC_FILE = "sounds/bgm.WAV";

    private final boolean available = !GraphicsEnvironment.isHeadless();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sound");
        t.setDaemon(true);
        return t;
    });
    private Clip music, eatA, eatB, undo, caught, win;
    private boolean muted = false, secondBite = false;

    public SoundPlayer() {
        run(() -> {
            eatA = tone(430, 820, 70, 0.20, 0);
            eatB = tone(820, 430, 70, 0.20, 0);
            undo = tone(560, 340, 110, 0.16, 0);
            caught = tone(880, 110, 850, 0.24, 11);
            win = melody(new int[]{523, 659, 784, 1047}, 130, 0.20);
            music = openMusic();
        });
    }

    public void eat() {
        secondBite = !secondBite;
        boolean second = secondBite;
        play(() -> second ? eatB : eatA);
    }

    public void undo() { play(() -> undo); }
    public void caught() { play(() -> caught); }
    public void win() { play(() -> win); }
    public boolean isMuted() { return muted; }

    public void musicOn() {
        run(() -> {
            if (music != null && !muted && !music.isRunning()) music.loop(Clip.LOOP_CONTINUOUSLY);
        });
    }

    public void musicOff() {
        run(() -> {
            if (music != null) music.stop();
        });
    }

    public void setMuted(boolean value) {
        muted = value;
    }

    private interface ClipSource { Clip get(); }

    private void play(ClipSource source) {
        if (muted) return;
        run(() -> {
            Clip clip = source.get();
            if (clip == null) return;
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        });
    }

    private void run(Runnable job) {
        if (available) worker.execute(job);
    }

    private Clip openMusic() {
        try (AudioInputStream in = AudioSystem.getAudioInputStream(new File(MUSIC_FILE))) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                ((FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN)).setValue(-14f);
            }
            return clip;
        } catch (Exception e) {
            System.err.println("背景音乐无法播放：" + e.getMessage());
            return null;
        }
    }

    /** 从 f0 滑到 f1 的一声。wobble 是颤音的频率，0 表示没有颤音。 */
    private static Clip tone(double f0, double f1, int ms, double volume, double wobble) {
        int n = (int) (RATE * ms / 1000);
        double[] wave = new double[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double k = i / (double) n;
            double f = f0 * Math.pow(f1 / f0, k) * (1 + (wobble > 0 ? 0.08 * Math.sin(2 * Math.PI * wobble * i / RATE) : 0));
            phase += 2 * Math.PI * f / RATE;
            wave[i] = (Math.sin(phase) + 0.25 * Math.sin(2 * phase)) * Math.sin(Math.PI * Math.sqrt(k)) * volume;
        }
        return open(wave);
    }

    private static Clip melody(int[] notes, int ms, double volume) {
        int each = (int) (RATE * ms / 1000), tail = (int) (RATE * 0.5);
        double[] wave = new double[each * notes.length + tail];
        for (int j = 0; j < notes.length; j++) {
            for (int i = 0; i < tail && j * each + i < wave.length; i++) {
                double t = i / RATE;
                wave[j * each + i] += Math.sin(2 * Math.PI * notes[j] * t) * Math.exp(-t * 7) * Math.min(1, i / 200.0) * volume;
            }
        }
        return open(wave);
    }

    private static Clip open(double[] wave) {
        byte[] data = new byte[wave.length * 2];
        for (int i = 0; i < wave.length; i++) {
            int v = (int) (Math.max(-1, Math.min(1, wave[i])) * 32767);
            data[i * 2] = (byte) v;
            data[i * 2 + 1] = (byte) (v >> 8);
        }
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(new AudioFormat(RATE, 16, 1, true, false), data, 0, data.length);
            return clip;
        } catch (Exception e) {
            return null;
        }
    }
}
