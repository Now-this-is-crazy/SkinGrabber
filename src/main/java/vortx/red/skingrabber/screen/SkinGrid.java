package vortx.red.skingrabber.screen;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import org.jspecify.annotations.Nullable;
import vortx.red.skingrabber.skin.GrabbedSkin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

final class SkinGrid extends AbstractScrollArea {

    static final int GAP = 4;

    private static final int ROW_HEIGHT = SkinTile.HEIGHT + GAP;
    private static final int COLUMN_WIDTH = SkinTile.WIDTH + GAP;

    private final EntityModelSet modelSet;
    private final Font font;
    private final Consumer<GrabbedSkin> onSelect;
    private Map<UUID, SkinTile> tiles = Map.of();
    private List<SkinTile> shown = List.of();

    SkinGrid(EntityModelSet modelSet, Font font, Consumer<GrabbedSkin> onSelect) {
        super(0, 0, 0, 0, CommonComponents.EMPTY, defaultSettings(ROW_HEIGHT / 2));
        this.modelSet = modelSet;
        this.font = font;
        this.onSelect = onSelect;
    }

    static int fitWidth(int availableWidth) {
        int columns = Math.max(1, (availableWidth - SCROLLBAR_WIDTH) / COLUMN_WIDTH);

        return columns * COLUMN_WIDTH + SCROLLBAR_WIDTH;
    }

    void setSkins(List<GrabbedSkin> skins) {
        Map<UUID, SkinTile> kept = new LinkedHashMap<>();

        for (GrabbedSkin skin : skins) {
            SkinTile tile = tiles.get(skin.id());

            if (tile == null) {
                tile = new SkinTile(skin, modelSet, font);
            }

            kept.put(skin.id(), tile);
        }

        tiles = kept;
        shown = List.copyOf(kept.values());
        refreshScrollAmount();
    }

    boolean isEmpty() {
        return shown.isEmpty();
    }

    private int getColumns() {
        return Math.max(1, (getWidth() - SCROLLBAR_WIDTH) / COLUMN_WIDTH);
    }

    private int getTileX(int index) {
        return getX() + (index % getColumns()) * COLUMN_WIDTH;
    }

    private int getTileY(int index) {
        return getY() + (index / getColumns()) * ROW_HEIGHT - (int) scrollAmount();
    }

    private @Nullable SkinTile findTileAt(double mouseX, double mouseY) {
        if (!isMouseOver(mouseX, mouseY) || mouseX >= scrollBarX()) {
            return null;
        }

        for (int index = 0; index < shown.size(); index++) {
            int x = getTileX(index);
            int y = getTileY(index);

            if (mouseX >= x && mouseX < x + SkinTile.WIDTH && mouseY >= y && mouseY < y + SkinTile.HEIGHT) {
                return shown.get(index);
            }
        }

        return null;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        SkinTile hovered = findTileAt(mouseX, mouseY);

        graphics.enableScissor(getX(), getY(), getRight(), getBottom());

        for (int index = 0; index < shown.size(); index++) {
            int y = getTileY(index);

            if (y + SkinTile.HEIGHT <= getY() || y >= getBottom()) {
                continue;
            }

            SkinTile tile = shown.get(index);
            tile.extract(graphics, font, getTileX(index), y, tile == hovered, mouseY);
        }

        graphics.disableScissor();

        if (hovered != null) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
        }

        extractScrollbar(graphics);

        if (hovered != null && hovered.isNameCut()) {
            graphics.setTooltipForNextFrame(font, hovered.getSkin().name(), mouseX, mouseY);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (updateScrolling(event)) {
            return;
        }

        SkinTile tile = findTileAt(event.x(), event.y());

        if (tile != null) {
            playButtonClickSound(Minecraft.getInstance().getSoundManager());
            onSelect.accept(tile.getSkin());
        }
    }

    @Override
    protected void handleCursor(GuiGraphicsExtractor graphics) {
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
    }

    @Override
    protected int contentHeight() {
        int rows = (shown.size() + getColumns() - 1) / getColumns();

        return Math.max(0, rows * ROW_HEIGHT - GAP);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }

}
