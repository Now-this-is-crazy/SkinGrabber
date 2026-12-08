package vortx.red.skingrabber.target;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import vortx.red.skingrabber.skin.GrabbedSkin;

public final class SkinTargetFinder {

    private static final double PICK_RANGE = 64.0D;
    private static final float NEAR_DEPTH = 0.25F;
    private static final float FAR_DEPTH = 0.75F;
    private static final double NAME_TAG_PADDING = 1.0D;
    private static final double SCORE_LINE_SPACING = 1.15D;

    private SkinTargetFinder() {
    }

    public static @Nullable Avatar findUnderCursor(Minecraft minecraft, double mouseX, double mouseY) {
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;

        if (level == null || player == null) {
            return null;
        }

        Camera camera = minecraft.gameRenderer.mainCamera();
        Vec3 start = camera.position();
        Vec3 direction = getCursorDirection(camera, minecraft.getWindow(), mouseX, mouseY);
        Vec3 end = start.add(direction.scale(PICK_RANGE));

        BlockHitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        double blockDistance = PICK_RANGE;

        if (blockHit.getType() != HitResult.Type.MISS) {
            blockDistance = start.distanceTo(blockHit.getLocation());
        }

        Avatar nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof Avatar avatar) || !isGrabbable(avatar, player)) {
                continue;
            }

            NameTagTracker.NameTag nameTag = NameTagTracker.find(avatar);
            boolean seeThrough = nameTag != null && nameTag.seeThrough();
            double distance = avatar.getBoundingBox().inflate(avatar.getPickRadius()).clip(start, end)
                    .map(start::distanceTo)
                    .orElse(Double.MAX_VALUE);

            if (distance < nearestDistance && (seeThrough || distance <= blockDistance)) {
                nearest = avatar;
                nearestDistance = distance;
            }
        }

        for (NameTagTracker.NameTag nameTag : NameTagTracker.listVisible()) {
            if (!isGrabbable(nameTag.avatar(), player)) {
                continue;
            }

            double distance = hitNameTag(minecraft.font, camera, nameTag, start, direction);

            if (distance < nearestDistance && (nameTag.seeThrough() || distance <= blockDistance)) {
                nearest = nameTag.avatar();
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    private static double hitNameTag(Font font, Camera camera, NameTagTracker.NameTag nameTag, Vec3 start, Vec3 direction) {
        Vec3 forward = toVec3(camera.forwardVector());
        double facing = direction.dot(forward);

        if (facing <= 0.0D) {
            return Double.MAX_VALUE;
        }

        double distance = nameTag.anchor().subtract(start).dot(forward) / facing;

        if (distance <= 0.0D) {
            return Double.MAX_VALUE;
        }

        Vec3 offset = start.add(direction.scale(distance)).subtract(nameTag.anchor());
        double horizontal = Math.abs(offset.dot(toVec3(camera.leftVector())));
        double vertical = offset.dot(toVec3(camera.upVector()));

        int textWidth = font.width(nameTag.name());
        double topPixels = NAME_TAG_PADDING;

        if (nameTag.score() != null) {
            textWidth = Math.max(textWidth, font.width(nameTag.score()));
            topPixels += font.lineHeight * SCORE_LINE_SPACING;
        }

        double halfWidth = (textWidth / 2.0D + NAME_TAG_PADDING) * EntityRenderer.NAMETAG_SCALE;
        double top = topPixels * EntityRenderer.NAMETAG_SCALE;
        double bottom = -(font.lineHeight + NAME_TAG_PADDING) * EntityRenderer.NAMETAG_SCALE;
        boolean inside = horizontal <= halfWidth && vertical >= bottom && vertical <= top;

        if (!inside) {
            return Double.MAX_VALUE;
        }

        return distance;
    }

    private static Vec3 getCursorDirection(Camera camera, Window window, double mouseX, double mouseY) {
        Matrix4f screenToWorld = camera.getViewRotationProjectionMatrix(new Matrix4f()).invert();
        float centeredX = (float) (mouseX / window.getGuiScaledWidth() * 2.0D - 1.0D);
        float centeredY = (float) (1.0D - mouseY / window.getGuiScaledHeight() * 2.0D);

        Vector4f nearPoint = screenToWorld.transform(new Vector4f(centeredX, centeredY, NEAR_DEPTH, 1.0F));
        Vector4f farPoint = screenToWorld.transform(new Vector4f(centeredX, centeredY, FAR_DEPTH, 1.0F));
        nearPoint.div(nearPoint.w);
        farPoint.div(farPoint.w);

        Vec3 direction = new Vec3(farPoint.x - nearPoint.x, farPoint.y - nearPoint.y, farPoint.z - nearPoint.z).normalize();

        if (direction.dot(toVec3(camera.forwardVector())) < 0.0D) {
            return direction.reverse();
        }

        return direction;
    }

    private static Vec3 toVec3(Vector3fc vector) {
        return new Vec3(vector.x(), vector.y(), vector.z());
    }

    private static boolean isGrabbable(Avatar avatar, LocalPlayer player) {
        return avatar != player && !avatar.isRemoved() && GrabbedSkin.hasSkin(avatar);
    }

}
