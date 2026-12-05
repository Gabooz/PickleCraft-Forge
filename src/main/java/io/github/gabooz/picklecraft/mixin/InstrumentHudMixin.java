package io.github.gabooz.picklecraft.mixin;

import io.github.gabooz.picklecraft.client.InstrumentHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class InstrumentHudMixin {
    @Shadow public abstract boolean isHidden();

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void picklecraft$drawInstruments(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        if (!isHidden()) InstrumentHud.extract(graphics);
    }
}
