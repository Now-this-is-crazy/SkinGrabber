package vortx.red.skingrabber.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.Avatar;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import vortx.red.skingrabber.SkinGrabber;
import vortx.red.skingrabber.skin.GrabbedSkin;
import vortx.red.skingrabber.skin.SkinCatalog;
import vortx.red.skingrabber.target.NameTagTracker;
import vortx.red.skingrabber.target.SkinTargetFinder;
import vortx.red.skingrabber.target.TargetHighlight;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class SkinMenuScreen extends Screen {

    private static final Component TITLE = Component.translatable("skingrabber.menu.title");
    private static final Component SEARCH_HINT = Component.translatable("skingrabber.menu.search");
    private static final Component NO_SKINS = Component.translatable("skingrabber.menu.empty").withStyle(ChatFormatting.GRAY);
    private static final Component NO_MATCHES = Component.translatable("skingrabber.menu.no_matches").withStyle(ChatFormatting.GRAY);
    private static final Component PICK = Component.translatable("skingrabber.pick.button");
    private static final List<Component> PICK_INSTRUCTIONS = List.of(
            Component.translatable("skingrabber.pick.instructions"),
            Component.translatable("skingrabber.pick.cancel").withStyle(ChatFormatting.GRAY)
    );
    private static final Component PICK_HINT = Component.translatable("skingrabber.pick.hover").withStyle(ChatFormatting.GRAY);
    private static final Identifier PICK_SPRITE = Identifier.fromNamespaceAndPath(SkinGrabber.MOD_ID, "picker");

    private static final int TITLE_Y = 8;
    private static final int SEARCH_Y = 22;
    private static final int SEARCH_WIDTH = Button.BIG_WIDTH;
    private static final int GRID_TOP = 50;
    private static final int GRID_BOTTOM_MARGIN = 36;
    private static final int GRID_SIDE_MARGIN = 16;
    private static final int FOOTER_BOTTOM_MARGIN = Button.DEFAULT_HEIGHT + Button.DEFAULT_SPACING;
    private static final int BUTTON_GAP = 4;
    private static final int PICK_BUTTON_SIZE = Button.DEFAULT_HEIGHT;
    private static final int PICK_SPRITE_WIDTH = 15;
    private static final int PICK_SPRITE_HEIGHT = 14;

    private List<GrabbedSkin> skins = List.of();
    private String query = "";
    private int refreshTicks;
    private @Nullable SkinGrid grid;
    private EditBox searchBox;
    private boolean picking;
    private @Nullable Avatar hoveredAvatar;

    public SkinMenuScreen() {
        super(TITLE);
    }

    @Override
    protected void init() {
        if (picking) {
            return;
        }

        int searchX = (width - SEARCH_WIDTH) / 2;
        addRenderableWidget(SpriteIconButton.builder(PICK, _ -> startPicking(), true)
                .sprite(PICK_SPRITE, PICK_SPRITE_WIDTH, PICK_SPRITE_HEIGHT)
                .width(PICK_BUTTON_SIZE)
                .withTootip()
                .build())
                .setPosition(searchX - BUTTON_GAP - PICK_BUTTON_SIZE, SEARCH_Y);

        searchBox = new EditBox(font, searchX, SEARCH_Y, SEARCH_WIDTH, Button.DEFAULT_HEIGHT, SEARCH_HINT);
        searchBox.setHint(SEARCH_HINT);
        searchBox.setValue(query);
        searchBox.setResponder(value -> {
            query = value;
            showMatches();
            Objects.requireNonNull(grid).setScrollAmount(0.0D);
        });
        addRenderableWidget(searchBox);

        if (grid == null) {
            grid = new SkinGrid(minecraft.getEntityModels(), font, this::openDetails);
        }

        int gridWidth = SkinGrid.fitWidth(width - GRID_SIDE_MARGIN * 2);
        grid.setPosition((width - gridWidth) / 2, GRID_TOP);
        grid.setWidth(gridWidth);
        grid.setHeight(Math.max(SkinTile.HEIGHT, height - GRID_TOP - GRID_BOTTOM_MARGIN));
        addRenderableWidget(grid);

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
                .bounds((width - Button.DEFAULT_WIDTH) / 2, height - FOOTER_BOTTOM_MARGIN, Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT)
                .build());

        addNewSkins();
        showMatches();
    }

    @Override
    protected void setInitialFocus() {
        if (!picking) {
            setInitialFocus(searchBox);
        }
    }

    @Override
    public void tick() {
        if (picking || ++refreshTicks < SharedConstants.TICKS_PER_SECOND) {
            return;
        }

        refreshTicks = 0;

        if (addNewSkins()) {
            showMatches();
        }
    }

    private boolean addNewSkins() {
        Set<UUID> known = skins.stream().map(GrabbedSkin::id).collect(Collectors.toSet());
        List<GrabbedSkin> added = SkinCatalog.listAvailable(minecraft).stream()
                .filter(skin -> !known.contains(skin.id()))
                .toList();

        if (added.isEmpty()) {
            return false;
        }

        skins = Stream.concat(skins.stream(), added.stream()).toList();

        return true;
    }

    private void showMatches() {
        Objects.requireNonNull(grid).setSkins(getMatches());
    }

    private List<GrabbedSkin> getMatches() {
        if (query.isBlank()) {
            return skins;
        }

        return skins.stream().filter(skin -> skin.matches(query.trim())).toList();
    }

    private void openDetails(GrabbedSkin skin) {
        minecraft.gui.setScreen(new SkinDetailScreen(this, skin));
    }

    private void startPicking() {
        picking = true;
        NameTagTracker.startTracking();
        rebuildWidgets();
    }

    private void stopPicking() {
        picking = false;
        hoveredAvatar = null;
        TargetHighlight.clear();
        NameTagTracker.stopTracking();
        rebuildWidgets();
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        if (!picking) {
            return super.mouseClicked(event, doubleClick);
        }

        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            stopPicking();

            return true;
        }

        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && hoveredAvatar != null) {
            Avatar picked = hoveredAvatar;
            AbstractWidget.playButtonClickSound(minecraft.getSoundManager());
            stopPicking();
            GrabbedSkin.fromAvatar(picked).ifPresent(this::openDetails);
        }

        return true;
    }

    @Override
    public void onClose() {
        if (picking) {
            stopPicking();

            return;
        }

        super.onClose();
    }

    @Override
    public void removed() {
        TargetHighlight.clear();
        NameTagTracker.stopTracking();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (!picking) {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (picking) {
            extractPicking(graphics, mouseX, mouseY);

            return;
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, TITLE_Y, CommonColors.WHITE);

        if (grid != null && grid.isEmpty()) {
            Component message = NO_MATCHES;

            if (skins.isEmpty()) {
                message = NO_SKINS;
            }

            graphics.centeredText(font, message, width / 2, GRID_TOP + SkinTile.HEIGHT / 2, CommonColors.WHITE);
        }
    }

    private void extractPicking(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        hoveredAvatar = SkinTargetFinder.findUnderCursor(minecraft, mouseX, mouseY);
        TargetHighlight.set(hoveredAvatar);

        if (hoveredAvatar != null) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
            graphics.setTooltipForNextFrame(font, List.of(hoveredAvatar.getName(), PICK_HINT), Optional.empty(), mouseX, mouseY);

            return;
        }

        graphics.setTooltipForNextFrame(font, PICK_INSTRUCTIONS, Optional.empty(), mouseX, mouseY);
    }

}
