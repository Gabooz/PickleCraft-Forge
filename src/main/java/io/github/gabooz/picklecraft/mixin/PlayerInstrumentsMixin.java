package io.github.gabooz.picklecraft.mixin;

import io.github.gabooz.picklecraft.instrument.Instruments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerInstrumentsMixin implements Instruments {
    @Unique private SimpleContainer picklecraft$instrumentSlots;

    @Override
    public SimpleContainer picklecraft$instruments() {
        if (picklecraft$instrumentSlots == null) {
            picklecraft$instrumentSlots = new SimpleContainer(COUNT) {
                @Override public int getMaxStackSize() { return 1; }
            };
        }
        return picklecraft$instrumentSlots;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void picklecraft$saveInstruments(ValueOutput output, CallbackInfo ci) {
        for (int i = 0; i < COUNT; i++) {
            output.store("picklecraft:instrument_" + i, ItemStack.OPTIONAL_CODEC, picklecraft$instruments().getItem(i));
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void picklecraft$loadInstruments(ValueInput input, CallbackInfo ci) {
        for (int i = 0; i < COUNT; i++) {
            picklecraft$instruments().setItem(i,
                input.read("picklecraft:instrument_" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
        }
    }

    @Inject(method = "dropEquipment", at = @At("TAIL"))
    private void picklecraft$dropInstruments(ServerLevel level, CallbackInfo ci) {
        var player = (Player) (Object) this;
        if (level.getGameRules().get(GameRules.KEEP_INVENTORY) || player.isSpectator()) return;
        for (int i = 0; i < COUNT; i++) {
            var stack = picklecraft$instruments().removeItemNoUpdate(i);
            if (!stack.isEmpty()) player.drop(stack, false, Prediction.SERVER_ONLY);
        }
    }
}
