package vortx.red.skingrabber.screen.action;

import net.minecraft.network.chat.Component;

public sealed interface Availability {

    Availability AVAILABLE = new Available();

    record Available() implements Availability {
    }

    record Unavailable(Component reason) implements Availability {
    }

}
