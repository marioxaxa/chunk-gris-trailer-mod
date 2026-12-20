package io.github.hytalejams.cacarecos;

import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.builtin.triggervolumes.effect.TriggerEffect;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.io.adapter.PacketAdapters;
import com.hypixel.hytale.server.core.io.adapter.PacketFilter;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.World;
import io.github.hytalejams.cacarecos.accessories.CacarecoRegistry;
import io.github.hytalejams.cacarecos.accessories.impl.BandOfRegeneration;
import io.github.hytalejams.cacarecos.command.GaiasTrailsCommand;
import io.github.hytalejams.cacarecos.command.TestCommand;
import io.github.hytalejams.cacarecos.components.PlayerCacarecosComponent;
import io.github.hytalejams.cacarecos.packets.AltPacket;
import io.github.hytalejams.cacarecos.systems.CacarecoDamageSystem;
import io.github.hytalejams.cacarecos.systems.CacarecoInventorySyncSystem;
import io.github.hytalejams.cacarecos.systems.CacarecoTickSystem;
import io.github.hytalejams.cacarecos.systems.CacarecoVisualSystem;
import io.github.hytalejams.cacarecos.systems.PlayerCacarecosJoinSystem;
import io.github.hytalejams.cacarecos.triggervolumes.RunCommand;

import javax.annotation.Nonnull;
import java.util.concurrent.CompletableFuture;

/**
 * This class serves as the entrypoint for your plugin. Use the setup method to register into game registries or add
 * event listeners.
 */
@SuppressWarnings("unused")
public class Cacarecos extends JavaPlugin {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static Cacarecos instance;
    private final CacarecoRegistry cacarecoRegistry = new CacarecoRegistry();


    public static Cacarecos getInstance() {
        return instance;
    }

    public Cacarecos(@Nonnull JavaPluginInit init) {
        super(init);

    }

    private PacketFilter inboundFilter;

    @Override
    protected void setup() {
        instance = this;
        LOGGER.atInfo().log("Setting up plugin " + this.getName() + " version " +
            this.getManifest().getVersion().toString());

        getCommandRegistry().registerCommand(new GaiasTrailsCommand());
        getCommandRegistry().registerCommand(new TestCommand());

        BandOfRegeneration bandOfRegeneration = new BandOfRegeneration();
        cacarecoRegistry.register(bandOfRegeneration);
        cacarecoRegistry.registerAlias("Cacarecos:Cacareco_Teste", bandOfRegeneration);

        var entityStoreRegistry = getEntityStoreRegistry();
        var playerCacarecosType = entityStoreRegistry.registerComponent(
            PlayerCacarecosComponent.class,
            "Cacarecos_PlayerData",
            PlayerCacarecosComponent.CODEC
        );
        PlayerCacarecosComponent.setComponentType(playerCacarecosType);

        entityStoreRegistry.registerSystem(new PlayerCacarecosJoinSystem());
        entityStoreRegistry.registerSystem(new CacarecoDamageSystem(cacarecoRegistry));
        entityStoreRegistry.registerSystem(new CacarecoInventorySyncSystem(cacarecoRegistry));
        entityStoreRegistry.registerSystem(new CacarecoVisualSystem(cacarecoRegistry));
        entityStoreRegistry.registerSystem(new CacarecoTickSystem(cacarecoRegistry));

        //PlayerPacketTracker.registerPacketCounters();

        AltPacket handler = new AltPacket();
        inboundFilter = PacketAdapters.registerInbound(new AltPacket());

        getCodecRegistry(TriggerEffect.CODEC).register("RunCommand", RunCommand.class, RunCommand.CODEC);
    }

    @Override
    protected void shutdown() {
        if (inboundFilter != null) {
            PacketAdapters.deregisterInbound(inboundFilter);
        }
    }

    @Override
    protected void start() {
        LOGGER.atInfo().log("Starting plugin " + this.getName());
    }

    public CompletableFuture<World> getGaiasTrailsInstance(World current) {
      return InstancesPlugin.get().spawnInstance("Cacarecos", current, new Transform());
    }

    public boolean isGaiasTrailsInstance(World test) {
      return test.getWorldConfig().getGameplayConfig().equals("Cacarecos");
    }
}
