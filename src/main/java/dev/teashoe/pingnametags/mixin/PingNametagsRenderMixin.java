package dev.teashoe.pingnametags.mixin;

import com.mojang.authlib.GameProfile;
import dev.teashoe.pingnametags.LatencyTextCache;
import dev.teashoe.pingnametags.TabListIndex;
import dev.teashoe.pingnametags.config.PingNametagsConfig;
import dev.teashoe.pingnametags.config.PingNametagsConfigManager;
import dev.teashoe.pingnametags.config.PingTextPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class PingNametagsRenderMixin {
    @Inject(
            method = "getNameTag(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/Component;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void modifyNameTag(Entity entity, CallbackInfoReturnable<Component> cir) {
        PingNametagsConfig config = PingNametagsConfigManager.getConfig();
        Component original = cir.getReturnValue();
        if (!config.getEnabled() || original == null || !(entity instanceof AbstractClientPlayer abstractClientPlayer)) {
            return;
        }

        GameProfile gameProfile = abstractClientPlayer.getGameProfile();

        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return;
        }

        PlayerInfo selectedEntry = TabListIndex.findUniqueByDisplayName(gameProfile.name());
        if (selectedEntry == null) {
            selectedEntry = connection.getPlayerInfo(gameProfile.id());
        }
        if (selectedEntry == null) {
            return;
        }

        PingTextPosition position = config.getPingTextPosition();
        Component latencyText = LatencyTextCache.get(selectedEntry.getLatency(), config.getPingTextFormatString(), position);

        Component newText = position == PingTextPosition.Left
                ? Component.empty().append(latencyText).append(original)
                : Component.empty().append(original).append(latencyText);

        cir.setReturnValue(newText);
    }
}
