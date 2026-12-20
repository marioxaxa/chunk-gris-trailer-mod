package io.github.hytalejams.cacarecos.util;

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.hytalejams.cacarecos.accessories.CacarecoContext;
import io.github.hytalejams.cacarecos.accessories.CacarecoDamageContext;
import org.joml.Vector3d;

import java.util.Collections;
import java.util.List;

public final class CacarecoEffects {
    private CacarecoEffects() {
    }

    public static void playSoundAtEntity(CacarecoContext context, String soundId) {
        playSoundAtEntity(context.world(), context.commandBuffer(), context.entityRef(), soundId);
    }

    public static void playSoundAtEntity(CacarecoDamageContext context, Ref<EntityStore> entityRef, String soundId) {
        World world = context.player().getWorld();
        if (world != null) {
            playSoundAtEntity(world, context.commandBuffer(), entityRef, soundId);
        }
    }

    public static void playSoundAtEntity(
        World world,
        CommandBuffer<EntityStore> commandBuffer,
        Ref<EntityStore> entityRef,
        String soundId
    ) {
        int soundIndex = SoundEvent.getAssetMap().getIndex(soundId);
        world.execute(() -> {
            TransformComponent transform = commandBuffer.getComponent(
                entityRef,
                EntityModule.get().getTransformComponentType()
            );
            if (transform != null) {
                SoundUtil.playSoundEvent3d(soundIndex, SoundCategory.SFX, transform.getPosition(), commandBuffer);
            }
        });
    }

    public static void playLocalSound(PlayerRef playerRef, String soundId) {
        int soundIndex = SoundEvent.getAssetMap().getIndex(soundId);
        SoundUtil.playSoundEvent2dToPlayer(playerRef, soundIndex, SoundCategory.SFX);
    }

    public static void playSoundAtPosition(World world, String soundId, Vector3d position) {
        int soundIndex = SoundEvent.getAssetMap().getIndex(soundId);
        Store<EntityStore> store = world.getEntityStore().getStore();
        world.execute(() -> SoundUtil.playSoundEvent3d(soundIndex, SoundCategory.SFX, position, store));
    }

    public static void spawnParticleAtEntity(CacarecoContext context, String particleId, double yOffset, float scale) {
        spawnParticleAtEntity(context.world(), context.commandBuffer(), context.entityRef(), particleId, yOffset, scale);
    }

    public static void spawnParticleAtEntity(
        CacarecoDamageContext context,
        Ref<EntityStore> entityRef,
        String particleId,
        double yOffset,
        float scale
    ) {
        World world = context.player().getWorld();
        if (world != null) {
            spawnParticleAtEntity(world, context.commandBuffer(), entityRef, particleId, yOffset, scale);
        }
    }

    public static void spawnParticleAtEntity(
        World world,
        CommandBuffer<EntityStore> commandBuffer,
        Ref<EntityStore> entityRef,
        String particleId,
        double yOffset,
        float scale
    ) {
        TransformComponent transform = commandBuffer.getComponent(
            entityRef,
            EntityModule.get().getTransformComponentType()
        );
        if (transform == null) {
            return;
        }

        Vector3d position = transform.getPosition();
        List<Ref<EntityStore>> viewers = collectNearbyPlayers(entityRef, position);
        world.execute(() -> ParticleUtil.spawnParticleEffect(
            particleId,
            position.x,
            position.y + yOffset,
            position.z,
            0.0F,
            0.0F,
            0.0F,
            scale,
            null,
            null,
            viewers,
            commandBuffer
        ));
    }

    public static void spawnParticleOnlyForEntity(
        World world,
        Store<EntityStore> store,
        Ref<EntityStore> entityRef,
        String particleId,
        double yOffset,
        float scale
    ) {
        TransformComponent transform = store.getComponent(
            entityRef,
            EntityModule.get().getTransformComponentType()
        );
        if (transform == null) {
            return;
        }

        Vector3d position = transform.getPosition();
        world.execute(() -> ParticleUtil.spawnParticleEffect(
            particleId,
            position.x,
            position.y + yOffset,
            position.z,
            0.0F,
            0.0F,
            0.0F,
            scale,
            null,
            null,
            Collections.singletonList(entityRef),
            store
        ));
    }

    private static List<Ref<EntityStore>> collectNearbyPlayers(Ref<EntityStore> entityRef, Vector3d position) {
        Store<EntityStore> store = entityRef.getStore();
        SpatialResource<Ref<EntityStore>, EntityStore> playerSpatialResource = store.getResource(
            EntityModule.get().getPlayerSpatialResourceType()
        );
        List<Ref<EntityStore>> results = SpatialResource.getThreadLocalReferenceList();
        results.clear();
        playerSpatialResource.getSpatialStructure().collect(position, 75.0, results);
        return List.copyOf(results);
    }
}
