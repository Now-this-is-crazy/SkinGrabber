package vortx.red.skingrabber.skin;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public record GrabbedSkin(
        UUID id,
        Component name,
        Property property,
        SkinTextures textures,
        Supplier<PlayerSkin> appearance
) {

    private static final String TEXTURES_PROPERTY = "textures";

    public static Optional<GrabbedSkin> fromAvatar(Avatar avatar) {
        return of(avatar.getUUID(), avatar.getName(), findProfile(avatar));
    }

    public static Optional<GrabbedSkin> fromPlayerInfo(PlayerInfo info) {
        GameProfile profile = info.getProfile();

        return of(profile.id(), Component.literal(profile.name()), profile);
    }

    public static boolean hasSkin(Avatar avatar) {
        return findTexturesProperty(findProfile(avatar)) != null;
    }

    private static GameProfile findProfile(Avatar avatar) {
        ResolvableProfile profile = avatar.getProfile();
        GameProfile partial = profile.partialProfile();

        if (findTexturesProperty(partial) != null) {
            return partial;
        }

        return Minecraft.getInstance().playerSkinRenderCache().lookup(profile)
                .getNow(Optional.empty())
                .map(PlayerSkinRenderCache.RenderInfo::gameProfile)
                .orElse(partial);
    }

    private static Optional<GrabbedSkin> of(UUID id, Component name, GameProfile profile) {
        Property property = findTexturesProperty(profile);

        if (property == null) {
            return Optional.empty();
        }

        return SkinTextures.decode(property.value(), profile.name(), id)
                .map(textures -> new GrabbedSkin(id, name, property, textures, lookUpAppearance(id, property)));
    }

    private static Supplier<PlayerSkin> lookUpAppearance(UUID id, Property property) {
        Property unsigned = new Property(TEXTURES_PROPERTY, property.value());
        GameProfile profile = new GameProfile(id, "", new PropertyMap(ImmutableMultimap.of(TEXTURES_PROPERTY, unsigned)));
        Supplier<Supplier<PlayerSkin>> lookup = Suppliers.memoize(() ->
                Minecraft.getInstance().getSkinManager().createLookup(profile, false)
        );

        return () -> lookup.get().get();
    }

    private static @Nullable Property findTexturesProperty(@Nullable GameProfile profile) {
        if (profile == null) {
            return null;
        }

        Collection<Property> properties = profile.properties().get(TEXTURES_PROPERTY);

        if (properties.isEmpty()) {
            return null;
        }

        return properties.iterator().next();
    }

    public String getTextureValue() {
        return property.value();
    }

    public boolean hasSignature() {
        return property.hasSignature() && !Objects.requireNonNull(property.signature()).isEmpty();
    }

    public @Nullable String getSignature() {
        return property.signature();
    }

    public boolean matches(String query) {
        String lowerQuery = query.toLowerCase(Locale.ROOT);

        return name.getString().toLowerCase(Locale.ROOT).contains(lowerQuery)
                || textures.profileName().toLowerCase(Locale.ROOT).contains(lowerQuery);
    }

}
