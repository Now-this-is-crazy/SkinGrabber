package vortx.red.skingrabber.screen.action.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vortx.red.skingrabber.screen.action.SkinAction;
import vortx.red.skingrabber.skin.GrabbedSkin;

import java.util.Optional;
import java.util.function.Function;

public record CopyAction(Component label, Function<GrabbedSkin, String> text) implements SkinAction {

    static final Component COPIED = Component.translatable("skingrabber.action.copied");

    @Override
    public Component getLabel() {
        return label;
    }

    @Override
    public Optional<Component> perform(Minecraft minecraft, Screen screen, GrabbedSkin skin) {
        minecraft.keyboardHandler.setClipboard(text.apply(skin));

        return Optional.of(COPIED);
    }

}
