package dev.teashoe.pingnametags;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class TabListIndex {
    private static Map<String, PlayerInfo> uniqueEntriesByDisplayName = Map.of();
    private static boolean dirty = true;

    public static void markDirty() {
        dirty = true;
    }

    public static void clear() {
        uniqueEntriesByDisplayName = Map.of();
        dirty = true;
    }

    public static void rebuildIfDirty(Minecraft client) {
        if (!dirty) {
            return;
        }
        ClientPacketListener connection = client.getConnection();
        if (connection == null) {
            return;
        }
        dirty = false;

        Map<String, PlayerInfo> entriesByDisplayName = new HashMap<>();
        Set<String> duplicateDisplayNames = new HashSet<>();
        for (PlayerInfo playerInfo : connection.getOnlinePlayers()) {
            Component displayName = playerInfo.getTabListDisplayName();
            if (displayName == null) {
                continue;
            }
            String displayNameString = displayName.getString();
            if (entriesByDisplayName.putIfAbsent(displayNameString, playerInfo) != null) {
                duplicateDisplayNames.add(displayNameString);
            }
        }
        duplicateDisplayNames.forEach(entriesByDisplayName::remove);

        uniqueEntriesByDisplayName = entriesByDisplayName;
    }

    public static PlayerInfo findUniqueByDisplayName(String displayName) {
        return uniqueEntriesByDisplayName.get(displayName);
    }
}
