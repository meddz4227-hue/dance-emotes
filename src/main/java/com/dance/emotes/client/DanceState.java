package com.dance.emotes.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Client-side record of who is dancing and since when (in world ticks). */
public final class DanceState {
    public record Entry(int dance, long startTick) {}
    private static final Map<UUID, Entry> DANCING = new ConcurrentHashMap<>();

    public static void start(UUID id, int dance, long tick) { DANCING.put(id, new Entry(dance, tick)); }
    public static void stop(UUID id) { DANCING.remove(id); }
    public static Entry get(UUID id) { return DANCING.get(id); }
    public static void clear() { DANCING.clear(); }
    private DanceState() {}
}
