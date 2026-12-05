package io.github.gabooz.picklecraft.mixin;

import io.github.gabooz.picklecraft.client.InstrumentSlotPanel;
import io.github.gabooz.picklecraft.instrument.Instruments;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeInstrumentSlotsMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
    @Shadow private static CreativeModeTab selectedTab;
    @Shadow private boolean hasClickedOutside;

    protected CreativeInstrumentSlotsMixin(CreativeModeInventoryScreen.ItemPickerMenu menu,
            net.minecraft.world.entity.player.Inventory inventory, net.minecraft.network.chat.Component title) {
        super(menu, inventory, title);
    }

    @ModifyArgs(method = "selectTab", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"))
    private void picklecraft$positionSlots(Args args) {
        int index = (int) args.get(1) - Instruments.FIRST_SLOT;
        if (index >= 0 && index < Instruments.COUNT) {
            args.set(2, Instruments.x(index));
            args.set(3, Instruments.y(index));
        }
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void picklecraft$drawSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta,
            CallbackInfo ci) {
        if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY) {
            InstrumentSlotPanel.draw(graphics, leftPos, topPos);
        }
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void picklecraft$insideSlots(double x, double y, int left, int top, CallbackInfoReturnable<Boolean> cir) {
        if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY && Instruments.contains(x - left, y - top)) {
            hasClickedOutside = false;
            cir.setReturnValue(false);
        }
    }
}
