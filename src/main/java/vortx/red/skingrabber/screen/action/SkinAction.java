package vortx.red.skingrabber.screen.action;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vortx.red.skingrabber.skin.GrabbedSkin;

import java.util.Optional;

public interface SkinAction {

    Component getLabel();

    default Optional<Component> getDescription() {
        return Optional.empty();
    }

    default Availability checkAvailability(Minecraft minecraft, GrabbedSkin skin) {
        return Availability.AVAILABLE;
    }

    Optional<Component> perform(Minecraft minecraft, Screen screen, GrabbedSkin skin);

}
