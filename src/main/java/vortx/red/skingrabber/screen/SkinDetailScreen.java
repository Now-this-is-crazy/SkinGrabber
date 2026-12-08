package vortx.red.skingrabber.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import org.jspecify.annotations.NonNull;
import vortx.red.skingrabber.screen.action.SkinAction;
import vortx.red.skingrabber.screen.action.SkinActionButton;
import vortx.red.skingrabber.screen.action.impl.CopyAction;
import vortx.red.skingrabber.screen.action.impl.CopyGiveCommandAction;
import vortx.red.skingrabber.screen.action.impl.CopySignatureAction;
import vortx.red.skingrabber.screen.action.impl.GetHeadAction;
import vortx.red.skingrabber.screen.action.impl.OpenSkinAction;
import vortx.red.skingrabber.skin.GrabbedSkin;

import java.util.ArrayList;
import java.util.List;

final class SkinDetailScreen extends Screen {

    private static final List<SkinAction> ACTIONS = List.of(
            new CopyAction(Component.translatable("skingrabber.action.copy_skin_url"), skin -> skin.textures().skinUrl()),
            new CopyAction(Component.translatable("skingrabber.action.copy_texture_value"), GrabbedSkin::getTextureValue),
            new CopySignatureAction(),
            new CopyGiveCommandAction(),
            new GetHeadAction(),
            new OpenSkinAction()
    );

    private static final int TITLE_Y = 8;
    private static final int CONTENT_TOP = 32;
    private static final int CONTENT_BOTTOM_MARGIN = 40;
    private static final int FOOTER_BOTTOM_MARGIN = Button.DEFAULT_HEIGHT + Button.DEFAULT_SPACING;
    private static final int MAX_MODEL_HEIGHT = 180;
    private static final float MODEL_ASPECT = 0.6F;
    private static final int COLUMN_GAP = 24;
    private static final int ACTION_SPACING = 24;
    private static final int OWNER_LINE_HEIGHT = 14;

    private final Screen parent;
    private final GrabbedSkin skin;
    private final List<SkinActionButton> actionButtons = new ArrayList<>();

    SkinDetailScreen(Screen parent, GrabbedSkin skin) {
        super(skin.name());
        this.parent = parent;
        this.skin = skin;
    }

    @Override
    protected void init() {
        actionButtons.clear();

        int contentHeight = height - CONTENT_TOP - CONTENT_BOTTOM_MARGIN;
        int modelHeight = Math.min(contentHeight, MAX_MODEL_HEIGHT);
        int modelWidth = (int) (modelHeight * MODEL_ASPECT);
        int columnWidth = Button.DEFAULT_WIDTH;
        int left = (width - (modelWidth + COLUMN_GAP + columnWidth)) / 2;
        int columnX = left + modelWidth + COLUMN_GAP;

        PlayerSkinWidget model = new PlayerSkinWidget(modelWidth, modelHeight, minecraft.getEntityModels(), skin.appearance());
        model.setPosition(left, CONTENT_TOP + (contentHeight - modelHeight) / 2);
        addRenderableWidget(model);

        String owner = skin.textures().profileName();
        boolean showOwner = !owner.isEmpty() && !owner.equals(skin.name().getString());

        int columnHeight = ACTIONS.size() * ACTION_SPACING;

        if (showOwner) {
            columnHeight += OWNER_LINE_HEIGHT;
        }

        int y = CONTENT_TOP + (contentHeight - columnHeight) / 2;

        if (showOwner) {
            Component ownerName = Component.literal(owner).withStyle(ChatFormatting.WHITE);
            StringWidget ownerLine = new StringWidget(Component.translatable("skingrabber.details.skin_owner", ownerName).withStyle(ChatFormatting.GRAY), font);
            ownerLine.setPosition(columnX, y);
            addRenderableWidget(ownerLine);
            y += OWNER_LINE_HEIGHT;
        }

        for (SkinAction action : ACTIONS) {
            SkinActionButton actionButton = new SkinActionButton(minecraft, this, action, skin, columnWidth);
            actionButton.getButton().setPosition(columnX, y);
            actionButton.tick(minecraft);
            addRenderableWidget(actionButton.getButton());
            actionButtons.add(actionButton);
            y += ACTION_SPACING;
        }

        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, _ -> onClose())
                .bounds((width - Button.DEFAULT_WIDTH) / 2, height - FOOTER_BOTTOM_MARGIN, Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT)
                .build());
    }

    @Override
    public void tick() {
        actionButtons.forEach(actionButton -> actionButton.tick(minecraft));
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, TITLE_Y, CommonColors.WHITE);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

}
