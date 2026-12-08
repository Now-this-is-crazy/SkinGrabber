package vortx.red.skingrabber.target;

import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

public final class TargetHighlight {

    private static @Nullable Entity highlighted;

    private TargetHighlight() {
    }

    public static void set(@Nullable Entity entity) {
        highlighted = entity;
    }

    public static void clear() {
        highlighted = null;
    }

    public static boolean isHighlighted(Entity entity) {
        return entity == highlighted;
    }

}
