package io.github.gabooz.picklecraft.mixin;

import io.github.gabooz.picklecraft.client.TradeReputationClient;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class MiningMusicMixin {
    @Inject(method = "getSituationalMusic", at = @At("RETURN"), cancellable = true)
    private void picklecraft$miningMusic(CallbackInfoReturnable<Music> cir) {
        var game = Minecraft.getInstance();
        var screen = game.gui.screen();
        if (TradeReputationClient.miningInWorld() && (screen == null || screen.getBackgroundMusic() == null)) {
            cir.setReturnValue(TradeReputationClient.MINING_MUSIC);
        }
    }
}
