package vortx.red.skingrabber.skin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.util.UndashedUuid;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public record SkinTextures(String profileName, UUID profileId, String skinUrl) {

    private static final Set<String> WEB_SCHEMES = Set.of("http", "https");

    public static Optional<SkinTextures> decode(String encoded, String fallbackName, UUID fallbackId) {
        try {
            JsonElement parsed = JsonParser.parseString(new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8));

            if (!(parsed instanceof JsonObject root)) {
                return Optional.empty();
            }

            String skinUrl = findSkinUrl(root);

            if (skinUrl == null || !isWebUrl(skinUrl)) {
                return Optional.empty();
            }

            String profileName = fallbackName;

            if (root.get("profileName") instanceof JsonElement name && name.isJsonPrimitive()) {
                profileName = name.getAsString();
            }

            UUID profileId = fallbackId;

            if (root.get("profileId") instanceof JsonElement id && id.isJsonPrimitive()) {
                profileId = UndashedUuid.fromStringLenient(id.getAsString());
            }

            return Optional.of(new SkinTextures(profileName, profileId, skinUrl));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private static @Nullable String findSkinUrl(JsonObject root) {
        if (!(root.get("textures") instanceof JsonObject textures)) {
            return null;
        }

        if (!(textures.get("SKIN") instanceof JsonObject skin)) {
            return null;
        }

        if (!(skin.get("url") instanceof JsonElement url) || !url.isJsonPrimitive()) {
            return null;
        }

        return url.getAsString();
    }

    private static boolean isWebUrl(String url) {
        String scheme = URI.create(url).getScheme();

        return scheme != null && WEB_SCHEMES.contains(scheme.toLowerCase(Locale.ROOT));
    }

}
