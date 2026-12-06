package io.github.gabooz.picklecraft.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import io.github.gabooz.picklecraft.client.TradeReputationClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Hud.class)
abstract class MiningHotbarMixin {
    @Redirect(method = "extractItemHotbar", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
        ordinal = 1))
    private void picklecraft$goldPickaxeSelection(GuiGraphicsExtractor graphics, RenderPipeline pipeline,
            Identifier sprite, int x, int y, int width, int height) {
        var player = Minecraft.getInstance().player;
        if (TradeReputationClient.miningInWorld() && player != null && player.getMainHandItem().is(ItemTags.PICKAXES)) {
            graphics.blitSprite(pipeline, sprite, x, y, width, height, 0xffffc84f);
        } else {
            graphics.blitSprite(pipeline, sprite, x, y, width, height);
        }
    }
}
