package vortx.red.skingrabber;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vortx.red.skingrabber.command.GrabSkinCommand;
import vortx.red.skingrabber.screen.SkinMenuScreen;

public final class SkinGrabber implements ClientModInitializer {

    public static final String MOD_ID = "skingrabber";
    public static final String MOD_NAME = "Skin Grabber";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing");

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) ->
                GrabSkinCommand.register(dispatcher)
        );

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        KeyMapping openMenuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key." + MOD_ID + ".open_menu", InputConstants.UNKNOWN.getValue(), category)
        );

        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while (openMenuKey.consumeClick()) {
                if (minecraft.level != null && minecraft.gui.screen() == null) {
                    minecraft.gui.setScreen(new SkinMenuScreen());
                }
            }
        });
    }

}
