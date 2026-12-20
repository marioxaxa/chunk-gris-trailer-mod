package io.github.hytalejams.cacarecos.systems;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.hytalejams.cacarecos.accessories.CacarecoContext;
import io.github.hytalejams.cacarecos.accessories.CacarecoInventoryScanner;
import io.github.hytalejams.cacarecos.accessories.CacarecoRegistry;
import io.github.hytalejams.cacarecos.components.PlayerCacarecosComponent;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.Set;

public class CacarecoInventorySyncSystem extends EntityTickingSystem<EntityStore> {
    private static final int SCAN_INTERVAL_TICKS = 20;

    private final CacarecoRegistry registry;
    private final CacarecoInventoryScanner scanner;

    public CacarecoInventorySyncSystem(CacarecoRegistry registry) {
        this.registry = registry;
        this.scanner = new CacarecoInventoryScanner(registry);
    }

    @Override
    public void tick(
        float delta,
        int index,
        @Nonnull ArchetypeChunk<EntityStore> chunk,
        @Nonnull Store<EntityStore> store,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        Ref<EntityStore> entityRef = chunk.getReferenceTo(index);
        if (!entityRef.isValid()) {
            return;
        }

        PlayerCacarecosComponent component = store.getComponent(entityRef, PlayerCacarecosComponent.getComponentType());
        if (component == null || !component.shouldScanInventory(SCAN_INTERVAL_TICKS)) {
            return;
        }

        Player player = store.getComponent(entityRef, Player.getComponentType());
        PlayerRef playerRef = store.getComponent(entityRef, PlayerRef.getComponentType());
        if (player == null || playerRef == null) {
            return;
        }

        World world = player.getWorld();
        if (world == null) {
            return;
        }

        Set<String> current = scanner.scan(entityRef, store);
        Set<String> previous = new HashSet<>(component.getActiveCacarecos());
        CacarecoContext context = new CacarecoContext(
            entityRef,
            store,
            commandBuffer,
            player,
            playerRef,
            world,
            component,
            delta,
            component.incrementAndGetTick()
        );

        for (String itemId : current) {
            if (!previous.contains(itemId)) {
                registry.get(itemId).ifPresent(cacareco -> cacareco.onActivate(context));
            }
        }

        for (String itemId : previous) {
            if (!current.contains(itemId)) {
                registry.get(itemId).ifPresent(cacareco -> cacareco.onDeactivate(context));
            }
        }

        component.setActiveCacarecos(current);
    }

    @NullableDecl
    @Override
    public Query<EntityStore> getQuery() {
        return Query.and(new Query[]{
            Player.getComponentType(),
            PlayerRef.getComponentType(),
            PlayerCacarecosComponent.getComponentType()
        });
    }
}
