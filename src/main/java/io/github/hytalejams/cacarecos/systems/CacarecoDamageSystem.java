package io.github.hytalejams.cacarecos.systems;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageEventSystem;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.hytalejams.cacarecos.accessories.CacarecoDamageContext;
import io.github.hytalejams.cacarecos.accessories.CacarecoRegistry;
import io.github.hytalejams.cacarecos.components.PlayerCacarecosComponent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashSet;

public class CacarecoDamageSystem extends DamageEventSystem {
    private final CacarecoRegistry registry;

    public CacarecoDamageSystem(CacarecoRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void handle(
        int index,
        @Nonnull ArchetypeChunk<EntityStore> chunk,
        @Nonnull Store<EntityStore> store,
        @Nonnull CommandBuffer<EntityStore> commandBuffer,
        @Nonnull Damage damage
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

        CacarecoDamageContext context = new CacarecoDamageContext(
            entityRef,
            store,
            commandBuffer,
            player,
            playerRef,
            component,
            damage
        );

        for (String itemId : new HashSet<>(component.getActiveCacarecos())) {
            registry.get(itemId).ifPresent(cacareco -> cacareco.onDamaged(context));
        }
    }

    @Nullable
    @Override
    public Query<EntityStore> getQuery() {
        return Query.and(new Query[]{
            Player.getComponentType(),
            PlayerRef.getComponentType(),
            PlayerCacarecosComponent.getComponentType()
        });
    }
}
