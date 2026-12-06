package io.github.gabooz.picklecraft.mixin;

import io.github.gabooz.picklecraft.trade.TradeReputation;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerList.class)
abstract class TradeJoinMessageMixin {
    @Redirect(method = "placeNewPlayer", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private void picklecraft$specialtyJoinMessage(PlayerList players, Component message, boolean overlay,
            Connection connection, ServerPlayer player, CommonListenerCookie cookie) {
        players.broadcastSystemMessage(TradeReputation.joinMessage(player, message), overlay);
    }
}
