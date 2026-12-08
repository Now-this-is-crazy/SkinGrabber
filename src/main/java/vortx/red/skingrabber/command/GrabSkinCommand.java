package vortx.red.skingrabber.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import vortx.red.skingrabber.screen.SkinMenuScreen;

import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class GrabSkinCommand {

    private static final List<String> COMMANDS = List.of("grabskin", "skingrabber");

    private GrabSkinCommand() {
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        COMMANDS.forEach(command ->
                dispatcher.register(literal(command).executes(GrabSkinCommand::openMenu))
        );
    }

    private static int openMenu(CommandContext<FabricClientCommandSource> context) {
        Minecraft minecraft = context.getSource().getClient();
        minecraft.schedule(() -> minecraft.gui.setScreen(new SkinMenuScreen()));

        return 1;
    }

}
