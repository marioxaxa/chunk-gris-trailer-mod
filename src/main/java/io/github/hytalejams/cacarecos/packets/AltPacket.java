package io.github.hytalejams.cacarecos.packets;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.MovementStates;
import com.hypixel.hytale.protocol.Packet;
import com.hypixel.hytale.protocol.Vector3d;
import com.hypixel.hytale.protocol.packets.player.ClientMovement;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.io.adapter.PlayerPacketFilter;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.hytalejams.cacarecos.pages.CacarecoSelectPage;

public class AltPacket implements PlayerPacketFilter {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    @Override
    public boolean test(PlayerRef playerRef, Packet packet) {

        if (packet instanceof ClientMovement clientMovement) {

            try {

                Object rawVelocity = packet.getClass().getField("velocity").get(packet);
                Vector3d velocity = rawVelocity != null ? (Vector3d) rawVelocity : null;

                Object rawState = packet.getClass().getField("movementStates").get(packet);
                MovementStates movementState = rawState != null ? (MovementStates) rawState : null;

                if (movementState != null) {
                    boolean isWalking = movementState.walking;
                    boolean isMoving = false;
                    if(velocity != null){
                        if( Math.abs(velocity.x) > 0.5 && Math.abs(velocity.z) > 0.5){
                            isMoving = true;
                        }
                    }
                    if(isWalking && !isMoving){

                        LOGGER.atInfo().log("Clicou no alt sem se mexer" );
                        Ref<EntityStore> ref = playerRef.getReference();


                        if (ref != null) {
                            Store<EntityStore> store = ref.getStore();

                            World world = store.getExternalData().getWorld();
                            world.execute(() -> {

                                Player player = store.getComponent(ref, Player.getComponentType());

                                CacarecoSelectPage page = new CacarecoSelectPage(playerRef);

                                if (player != null) {
                                    player.getPageManager().openCustomPage(ref, store, page);
                                }

                            });
                        }
                    }

                }


            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            } catch (NoSuchFieldException e) {
                throw new RuntimeException(e);
            }


        }

        return false;
    }
}
