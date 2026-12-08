package vortx.red.skingrabber.skin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

public final class SkinCatalog {

    private static final Pattern ACCOUNT_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");

    private SkinCatalog() {
    }

    public static List<GrabbedSkin> listAvailable(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        LocalPlayer self = minecraft.player;
        ClientPacketListener connection = minecraft.getConnection();

        if (level == null || self == null || connection == null) {
            return List.of();
        }

        List<Avatar> nearby = new ArrayList<>();

        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof Avatar avatar && avatar != self) {
                nearby.add(avatar);
            }
        }

        nearby.sort(Comparator.comparingDouble(self::distanceToSqr));

        Map<UUID, GrabbedSkin> skins = new LinkedHashMap<>();
        nearby.forEach(avatar ->
                GrabbedSkin.fromAvatar(avatar).ifPresent(skin -> skins.putIfAbsent(skin.id(), skin))
        );

        connection.getListedOnlinePlayers().stream()
                .filter(info -> ACCOUNT_NAME.matcher(info.getProfile().name()).matches())
                .sorted(Comparator.comparing((PlayerInfo info) -> info.getProfile().name(), String.CASE_INSENSITIVE_ORDER))
                .forEach(info ->
                        GrabbedSkin.fromPlayerInfo(info).ifPresent(skin -> skins.putIfAbsent(skin.id(), skin))
                );

        return List.copyOf(skins.values());
    }

}
