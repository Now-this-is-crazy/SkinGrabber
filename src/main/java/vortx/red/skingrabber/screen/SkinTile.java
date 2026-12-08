package vortx.red.skingrabber.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;
import vortx.red.skingrabber.skin.GrabbedSkin;

final class SkinTile {

    static final int WIDTH = 56;
    static final int HEIGHT = 84;

    private static final int NAME_HEIGHT = 12;
    private static final int PADDING = 2;
    private static final float SPIN_DEGREES_PER_MILLI = 0.12F;
    private static final float RETURN_RATE_PER_MILLI = 0.01F;
    private static final float FULL_TURN = 360.0F;
    private static final float MAX_HEAD_PITCH_DEGREES = 40.0F;
    private static final long MAX_FRAME_MILLIS = 100L;
    private static final int HOVER_BACKGROUND = 0x30FFFFFF;
    public static final String ELLIPSIS = "...";

    private final GrabbedSkin skin;
    private final EntityModelSet modelSet;
    private final String shownName;
    private @Nullable SkinModels models;
    private float rotationY = PlayerSkinWidget.DEFAULT_ROTATION_Y;
    private float headPitch;
    private long lastFrameMillis;

    SkinTile(GrabbedSkin skin, EntityModelSet modelSet, Font font) {
        this.skin = skin;
        this.modelSet = modelSet;
        this.shownName = fitName(font, skin.name().getString(), WIDTH - PADDING * 2);
    }

    private static String fitName(Font font, String name, int maxWidth) {
        if (font.width(name) <= maxWidth) {
            return name;
        }

        return font.plainSubstrByWidth(name, maxWidth - font.width(ELLIPSIS)) + ELLIPSIS;
    }

    GrabbedSkin getSkin() {
        return skin;
    }

    boolean isNameCut() {
        return !shownName.equals(skin.name().getString());
    }

    void extract(GuiGraphicsExtractor graphics, Font font, int x, int y, boolean hovered, int mouseY) {
        if (hovered) {
            graphics.fill(x, y, x + WIDTH, y + HEIGHT, HOVER_BACKGROUND);
            graphics.outline(x, y, WIDTH, HEIGHT, CommonColors.WHITE);
        }

        int modelBottom = y + HEIGHT - NAME_HEIGHT;
        PlayerSkin appearance = skin.appearance().get();
        float scale = PlayerSkinWidget.FIT_SCALE * (modelBottom - y - PADDING) / PlayerSkinWidget.MODEL_HEIGHT;
        long elapsed = advanceFrame();
        updateRotation(hovered, elapsed);
        updateHeadPitch(hovered, elapsed, (mouseY - (y + HEIGHT / 2.0F)) / (HEIGHT / 2.0F));

        if (models == null) {
            models = SkinModels.bake(modelSet);
        }

        Model.Simple model = models.get(appearance.model());
        model.root().getChild(PartNames.HEAD).xRot = headPitch * Mth.DEG_TO_RAD;
        graphics.skin(
                model, appearance.body().texturePath(), scale, PlayerSkinWidget.DEFAULT_ROTATION_X, rotationY,
                -PlayerSkinWidget.MODEL_HEIGHT / 2.0F, x, y + PADDING, x + WIDTH, modelBottom
        );

        graphics.centeredText(font, shownName, x + WIDTH / 2, modelBottom + 2, CommonColors.WHITE);
    }

    private void updateRotation(boolean hovered, long elapsed) {
        if (hovered) {
            rotationY += elapsed * SPIN_DEGREES_PER_MILLI;

            return;
        }

        float rest = PlayerSkinWidget.DEFAULT_ROTATION_Y + Math.round((rotationY - PlayerSkinWidget.DEFAULT_ROTATION_Y) / FULL_TURN) * FULL_TURN;
        rotationY += (rest - rotationY) * Math.min(1.0F, elapsed * RETURN_RATE_PER_MILLI);
    }

    private void updateHeadPitch(boolean hovered, long elapsed, float cursorOffset) {
        float target = 0.0F;

        if (hovered) {
            target = Math.clamp(cursorOffset, -1.0F, 1.0F) * MAX_HEAD_PITCH_DEGREES;
        }

        headPitch += (target - headPitch) * Math.min(1.0F, elapsed * RETURN_RATE_PER_MILLI);
    }

    private long advanceFrame() {
        long now = Util.getMillis();
        long elapsed = 0L;

        if (lastFrameMillis != 0L) {
            elapsed = Math.min(now - lastFrameMillis, MAX_FRAME_MILLIS);
        }

        lastFrameMillis = now;

        return elapsed;
    }

}
