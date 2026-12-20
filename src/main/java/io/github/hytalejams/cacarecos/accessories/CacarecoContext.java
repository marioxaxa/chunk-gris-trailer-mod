package io.github.hytalejams.cacarecos.accessories;

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.hytalejams.cacarecos.components.PlayerCacarecosComponent;

public record CacarecoContext(
    Ref<EntityStore> entityRef,
    Store<EntityStore> store,
    CommandBuffer<EntityStore> commandBuffer,
    Player player,
    PlayerRef playerRef,
    World world,
    PlayerCacarecosComponent component,
    float delta,
    long tick
) {
}
