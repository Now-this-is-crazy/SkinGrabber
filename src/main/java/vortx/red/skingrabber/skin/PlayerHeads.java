package vortx.red.skingrabber.skin;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

public final class PlayerHeads {

    private static final String TEXTURES_PROPERTY = "textures";

    private PlayerHeads() {
    }

    public static ItemStack createHead(GrabbedSkin skin) {
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponents.PROFILE, createProfile(skin));

        return head;
    }

    public static String createGiveCommand(GrabbedSkin skin) {
        String profile = ResolvableProfile.CODEC.encodeStart(NbtOps.INSTANCE, createProfile(skin)).getOrThrow().toString();

        return "/give @s minecraft:player_head[minecraft:profile=" + profile + "]";
    }

    private static ResolvableProfile createProfile(GrabbedSkin skin) {
        Property textures = new Property(TEXTURES_PROPERTY, skin.getTextureValue());
        PropertyMap properties = new PropertyMap(ImmutableMultimap.of(TEXTURES_PROPERTY, textures));
        String name = skin.textures().profileName();

        if (!StringUtil.isValidPlayerName(name)) {
            name = "";
        }

        GameProfile profile = new GameProfile(skin.textures().profileId(), name, properties);

        return ResolvableProfile.createResolved(profile);
    }

}
