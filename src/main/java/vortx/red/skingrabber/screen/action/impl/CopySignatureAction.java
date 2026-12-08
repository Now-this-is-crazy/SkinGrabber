package vortx.red.skingrabber.screen.action.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vortx.red.skingrabber.screen.action.SkinAction;
import vortx.red.skingrabber.screen.action.Availability;
import vortx.red.skingrabber.skin.GrabbedSkin;

import java.util.Objects;
import java.util.Optional;

public final class CopySignatureAction implements SkinAction {

    private static final Component LABEL = Component.translatable("skingrabber.action.copy_signature");
    private static final Component UNSIGNED = Component.translatable("skingrabber.action.copy_signature.unsigned");

    @Override
    public Component getLabel() {
        return LABEL;
    }

    @Override
    public Availability checkAvailability(Minecraft minecraft, GrabbedSkin skin) {
        if (!skin.hasSignature()) {
            return new Availability.Unavailable(UNSIGNED);
        }

        return Availability.AVAILABLE;
    }

    @Override
    public Optional<Component> perform(Minecraft minecraft, Screen screen, GrabbedSkin skin) {
        minecraft.keyboardHandler.setClipboard(Objects.requireNonNull(skin.getSignature()));

        return Optional.of(CopyAction.COPIED);
    }

}
