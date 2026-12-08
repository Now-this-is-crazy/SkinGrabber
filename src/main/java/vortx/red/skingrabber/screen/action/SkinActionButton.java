package vortx.red.skingrabber.screen.action;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import vortx.red.skingrabber.skin.GrabbedSkin;

public final class SkinActionButton {

    private static final int FEEDBACK_TICKS = 30;

    private final SkinAction action;
    private final GrabbedSkin skin;
    private final Button button;
    private int feedbackTicks;
    private @Nullable Availability availability;

    public SkinActionButton(Minecraft minecraft, Screen screen, SkinAction action, GrabbedSkin skin, int width) {
        this.action = action;
        this.skin = skin;
        this.button = Button.builder(action.getLabel(), _ -> perform(minecraft, screen))
                .width(width)
                .build();
    }

    public Button getButton() {
        return button;
    }

    public void tick(Minecraft minecraft) {
        if (feedbackTicks > 0 && --feedbackTicks == 0) {
            button.setMessage(action.getLabel());
        }

        Availability current = action.checkAvailability(minecraft, skin);

        if (current.equals(availability)) {
            return;
        }

        availability = current;

        switch (current) {
            case Availability.Available() -> {
                button.active = true;
                button.setTooltip(action.getDescription().map(Tooltip::create).orElse(null));
            }
            case Availability.Unavailable(Component reason) -> {
                button.active = false;
                button.setTooltip(Tooltip.create(reason));
            }
        }
    }

    private void perform(Minecraft minecraft, Screen screen) {
        action.perform(minecraft, screen, skin).ifPresent(feedback -> {
            button.setMessage(feedback);
            feedbackTicks = FEEDBACK_TICKS;
        });
    }

}
