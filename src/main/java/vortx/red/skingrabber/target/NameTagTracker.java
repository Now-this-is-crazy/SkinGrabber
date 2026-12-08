package vortx.red.skingrabber.target;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class NameTagTracker {

    private static final double ATTACHMENT_OFFSET_Y = 0.5D;
    private static final long VISIBLE_NANOS = 250_000_000L;

    private static final Map<Avatar, NameTag> nameTags = new HashMap<>();
    private static boolean tracking;

    private NameTagTracker() {
    }

    public static void startTracking() {
        tracking = true;
    }

    public static void stopTracking() {
        tracking = false;
        nameTags.clear();
    }

    public static void record(Avatar avatar, EntityRenderState state) {
        if (!tracking) {
            return;
        }

        if (state.nameTag == null || state.nameTagAttachment == null) {
            nameTags.remove(avatar);

            return;
        }

        Vec3 anchor = new Vec3(state.x, state.y + ATTACHMENT_OFFSET_Y, state.z).add(state.nameTagAttachment);
        nameTags.put(avatar, new NameTag(avatar, anchor, state.nameTag, state.scoreText, !state.isDiscrete, System.nanoTime()));
    }

    static List<NameTag> listVisible() {
        long now = System.nanoTime();
        nameTags.values().removeIf(nameTag ->
                now - nameTag.seenAtNanos() > VISIBLE_NANOS || nameTag.avatar().isRemoved()
        );

        return new ArrayList<>(nameTags.values());
    }

    static @Nullable NameTag find(Avatar avatar) {
        NameTag nameTag = nameTags.get(avatar);

        if (nameTag == null || System.nanoTime() - nameTag.seenAtNanos() > VISIBLE_NANOS) {
            return null;
        }

        return nameTag;
    }

    record NameTag(
            Avatar avatar,
            Vec3 anchor,
            Component name,
            @Nullable Component score,
            boolean seeThrough,
            long seenAtNanos
    ) {
    }

}
