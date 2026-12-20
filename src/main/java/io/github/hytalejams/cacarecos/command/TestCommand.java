package io.github.hytalejams.cacarecos.command;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.commands.player.PlayerCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import io.github.hytalejams.cacarecos.Cacarecos;

import javax.annotation.Nonnull;

public class TestCommand extends CommandBase {


    public TestCommand() {
        super("Teste", "Só pra testar se funciona");
    }

    @Override
    protected void executeSync(@Nonnull CommandContext commandContext) {
        var ref = commandContext.senderAsPlayerRef();
        if (ref == null) {
            commandContext.sendMessage(Message.raw("Só player pode rodar isso"));
            return;
        }

        commandContext.sendMessage(Message.raw("Vai se fudeeeeer triz beeeeem muito"));


    }
}
