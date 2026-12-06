package io.github.gabooz.picklecraft.mixin;

import io.github.gabooz.picklecraft.client.TradeReputationClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class MiningMenuMixin {
    @Inject(method = "extractPanorama", at = @At("HEAD"), cancellable = true)
    private void picklecraft$miningMenu(GuiGraphicsExtractor graphics, float delta, CallbackInfo ci) {
        if ((Object) this instanceof TitleScreen && TradeReputationClient.miningMenu()) {
            TradeReputationClient.drawMiningMenu(graphics);
            ci.cancel();
        }
    }
}
