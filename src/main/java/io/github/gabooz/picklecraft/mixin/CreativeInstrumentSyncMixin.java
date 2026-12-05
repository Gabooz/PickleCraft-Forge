package io.github.gabooz.picklecraft.mixin;

import io.github.gabooz.picklecraft.instrument.Instruments;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class CreativeInstrumentSyncMixin {
    @ModifyConstant(method = "handleSetCreativeModeSlot", constant = @Constant(intValue = 45))
    private int picklecraft$lastCreativeSlot(int lastVanillaSlot) {
        return Instruments.FIRST_SLOT + Instruments.COUNT - 1;
    }
}
