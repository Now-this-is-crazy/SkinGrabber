package vortx.red.skingrabber.screen.action.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vortx.red.skingrabber.screen.action.SkinAction;
import vortx.red.skingrabber.skin.GrabbedSkin;

import java.net.URI;
import java.util.Optional;

public final class OpenSkinAction implements SkinAction {

    private static final Component LABEL = Component.translatable("skingrabber.action.open_skin");

    @Override
    public Component getLabel() {
        return LABEL;
    }

    @Override
    public Optional<Component> perform(Minecraft minecraft, Screen screen, GrabbedSkin skin) {
        ConfirmLinkScreen.confirmLinkNow(screen, URI.create(skin.textures().skinUrl()));

        return Optional.empty();
    }

}
