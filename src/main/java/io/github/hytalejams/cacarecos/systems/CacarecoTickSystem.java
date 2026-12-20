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
import io.github.hytalejams.cacarecos.accessories.CacarecoRegistry;
import io.github.hytalejams.cacarecos.components.PlayerCacarecosComponent;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

import javax.annotation.Nonnull;
import java.util.HashSet;

public class CacarecoTickSystem extends EntityTickingSystem<EntityStore> {
    private final CacarecoRegistry registry;

    public CacarecoTickSystem(CacarecoRegistry registry) {
        this.registry = registry;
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

        Player player = store.getComponent(entityRef, Player.getComponentType());
        PlayerRef playerRef = store.getComponent(entityRef, PlayerRef.getComponentType());
        PlayerCacarecosComponent component = store.getComponent(entityRef, PlayerCacarecosComponent.getComponentType());
        if (player == null || playerRef == null || component == null) {
            return;
        }

        World world = player.getWorld();
        if (world == null) {
            return;
        }

        component.tickCooldowns();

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

        for (String itemId : new HashSet<>(component.getActiveCacarecos())) {
            registry.get(itemId).ifPresent(cacareco -> cacareco.onTick(context));
        }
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
