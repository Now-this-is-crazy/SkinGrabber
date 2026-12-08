package vortx.red.skingrabber.screen.action.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vortx.red.skingrabber.screen.action.SkinAction;
import vortx.red.skingrabber.skin.GrabbedSkin;
import vortx.red.skingrabber.skin.PlayerHeads;

import java.util.Optional;

public final class CopyGiveCommandAction implements SkinAction {

    private static final Component LABEL = Component.translatable("skingrabber.action.copy_give_command");
    private static final Component DESCRIPTION = Component.translatable("skingrabber.action.copy_give_command.description");

    @Override
    public Component getLabel() {
        return LABEL;
    }

    @Override
    public Optional<Component> getDescription() {
        return Optional.of(DESCRIPTION);
    }

    @Override
    public Optional<Component> perform(Minecraft minecraft, Screen screen, GrabbedSkin skin) {
        minecraft.keyboardHandler.setClipboard(PlayerHeads.createGiveCommand(skin));

        return Optional.of(CopyAction.COPIED);
    }

}
