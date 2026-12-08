package com.devnov.music;

import javazoom.jl.decoder.*;
import javax.sound.sampled.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Decodes a whole MP3 into memory, then plays it on its own thread. */
public final class Player {
    public static volatile float volume = 1f;   // 0..5
    public static volatile boolean muted, paused;
    public static volatile String status = "";
    public static volatile Path current;

    private static volatile short[] pcm;
    private static volatile int pos, rate = 44100, channels = 2;
    private static volatile int generation;

    public static synchronized void play(Path file) {
        int gen = ++generation;
        current = file;
        pcm = null;
        pos = 0;
        paused = false;
        status = "Loading...";
        Thread t = new Thread(() -> run(file, gen), "devnov-music");
        t.setDaemon(true);
        t.start();
    }

    public static boolean loaded() { return pcm != null; }

    public static float progress() {
        short[] d = pcm;
        return d == null ? 0f : (float) pos / d.length;
    }

    public static void seek(double fraction) {
        short[] d = pcm;
        if (d == null) return;
        int p = (int) (Math.max(0, Math.min(1, fraction)) * d.length);
        pos = p - p % channels;
    }

    public static String time() {
        short[] d = pcm;
        if (d == null) return status;
        return clock(pos) + " / " + clock(d.length);
    }

    private static String clock(int samples) {
        int s = samples / (rate * channels);
        return String.format("%d:%02d", s / 60, s % 60);
    }

    private static void run(Path file, int gen) {
        try {
            short[] data = decode(file, gen);
            if (gen != generation) return;
            AudioFormat format = new AudioFormat(rate, 16, channels, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format, 4096 * channels * 2);
                line.start();
                pcm = data;
                status = "";
                byte[] out = new byte[1024 * channels * 2];
                while (gen == generation) {
                    if (paused || pos >= data.length) {
                        Thread.sleep(20);
                        continue;
                    }
                    int start = pos;
                    int n = Math.min(out.length / 2, data.length - start);
                    float gain = muted ? 0f : volume;
                    for (int i = 0; i < n; i++) {
                        int v = Math.max(-32768, Math.min(32767, Math.round(data[start + i] * gain)));
                        out[i * 2] = (byte) v;
                        out[i * 2 + 1] = (byte) (v >> 8);
                    }
                    line.write(out, 0, n * 2);
                    if (pos == start) pos = start + n;   // keep a seek made while writing
                }
            }
        } catch (Throwable e) {
            if (gen == generation) status = "Cannot play this file";
            e.printStackTrace();
        }
    }

    private static short[] decode(Path file, int gen) throws Exception {
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file))) {
            Bitstream stream = new Bitstream(in);
            Decoder decoder = new Decoder();
            short[] all = new short[1 << 20];
            int size = 0;
            Header header;
            while (gen == generation && (header = stream.readFrame()) != null) {
                SampleBuffer buf = (SampleBuffer) decoder.decodeFrame(header, stream);
                rate = buf.getSampleFrequency();
                channels = buf.getChannelCount();
                int n = buf.getBufferLength();
                if (size + n > all.length) all = Arrays.copyOf(all, all.length * 2);
                System.arraycopy(buf.getBuffer(), 0, all, size, n);
                size += n;
                stream.closeFrame();
            }
            if (size == 0) throw new IOException("no audio");
            return Arrays.copyOf(all, size);
        }
    }
}
