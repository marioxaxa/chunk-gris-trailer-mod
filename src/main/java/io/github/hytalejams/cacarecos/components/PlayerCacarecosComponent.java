package io.github.hytalejams.cacarecos.components;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PlayerCacarecosComponent implements Component<EntityStore> {
    private static ComponentType<EntityStore, PlayerCacarecosComponent> TYPE;

    public static final BuilderCodec<PlayerCacarecosComponent> CODEC = BuilderCodec
        .builder(PlayerCacarecosComponent.class, PlayerCacarecosComponent::new)
        .build();

    private final Set<String> activeCacarecos = new HashSet<>();
    private final Map<String, Integer> counters = new HashMap<>();
    private final Map<String, Integer> cooldowns = new HashMap<>();
    private final Map<String, Integer> timers = new HashMap<>();
    private int inventoryScanTicks;
    private long tick;
    private boolean visualsDirty;

    public static void setComponentType(ComponentType<EntityStore, PlayerCacarecosComponent> type) {
        TYPE = type;
    }

    public static ComponentType<EntityStore, PlayerCacarecosComponent> getComponentType() {
        return TYPE;
    }

    public Set<String> getActiveCacarecos() {
        return activeCacarecos;
    }

    public boolean isActive(String itemId) {
        return activeCacarecos.contains(itemId);
    }

    public void setActiveCacarecos(Set<String> itemIds) {
        if (!activeCacarecos.equals(itemIds)) {
            markVisualsDirty();
        }

        activeCacarecos.clear();
        activeCacarecos.addAll(itemIds);
    }

    public void markVisualsDirty() {
        visualsDirty = true;
    }

    public boolean consumeVisualsDirty() {
        boolean dirty = visualsDirty;
        visualsDirty = false;
        return dirty;
    }

    public int incrementCounter(String key) {
        int value = counters.getOrDefault(key, 0) + 1;
        counters.put(key, value);
        return value;
    }

    public void resetCounter(String key) {
        counters.put(key, 0);
    }

    public void setCooldown(String key, int ticks) {
        cooldowns.put(key, Math.max(0, ticks));
    }

    public boolean hasCooldown(String key) {
        return cooldowns.getOrDefault(key, 0) > 0;
    }

    public void tickCooldowns() {
        cooldowns.replaceAll((key, value) -> Math.max(0, value - 1));
    }

    public boolean interval(String key, int intervalTicks) {
        int value = timers.getOrDefault(key, 0) + 1;
        if (value >= intervalTicks) {
            timers.put(key, 0);
            return true;
        }

        timers.put(key, value);
        return false;
    }

    public void resetTimer(String key) {
        timers.put(key, 0);
    }

    public boolean shouldScanInventory(int intervalTicks) {
        inventoryScanTicks++;
        if (inventoryScanTicks < intervalTicks) {
            return false;
        }

        inventoryScanTicks = 0;
        return true;
    }

    public long incrementAndGetTick() {
        tick++;
        return tick;
    }

    @NullableDecl
    @Override
    public PlayerCacarecosComponent clone() {
        PlayerCacarecosComponent copy = new PlayerCacarecosComponent();
        copy.activeCacarecos.addAll(activeCacarecos);
        copy.counters.putAll(counters);
        copy.cooldowns.putAll(cooldowns);
        copy.timers.putAll(timers);
        copy.inventoryScanTicks = inventoryScanTicks;
        copy.tick = tick;
        copy.visualsDirty = visualsDirty;
        return copy;
    }
}
