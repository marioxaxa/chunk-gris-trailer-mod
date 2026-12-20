package io.github.hytalejams.cacarecos.command;

import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import io.github.hytalejams.cacarecos.Cacarecos;

import javax.annotation.Nonnull;

public class GaiasTrailsCommand extends CommandBase {
  public GaiasTrailsCommand() {
    super("gaiastrails", "Sends you to a new Gaia's Trails instance.");
  }

  @Override
  protected void executeSync(@Nonnull CommandContext commandContext) {
    var ref = commandContext.senderAsPlayerRef();
    if (ref == null) {
      commandContext.sendMessage(Message.raw("Only players can run this command!"));
      return;
    }

    var store = ref.getStore();
    var world = store.getExternalData().getWorld();
    var plugin = Cacarecos.getInstance();

    if (plugin.isGaiasTrailsInstance(world)) {
      commandContext.sendMessage(Message.raw("You are already in the Gaia's Trails!"));
      return;
    }

    world.execute(() -> {
      if (!ref.isValid()) return;

      var transform = store.getComponent(ref, TransformComponent.getComponentType());
      if (transform == null) return;

      var returnPoint = transform.getTransform().clone();
      InstancesPlugin.teleportPlayerToLoadingInstance(ref, store,
          plugin.getGaiasTrailsInstance(world), returnPoint);
    });


  }

  @Override
  public boolean hasPermission(@Nonnull CommandSender sender) {
    return true;
  }
}
