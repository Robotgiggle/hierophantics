package robotgiggle.hierophantics.neoforge.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import robotgiggle.hierophantics.HierophanticsClient;

@Mixin(AbstractContainerScreen.class)
public class ForgeAbstractContainerScreenMixin {
    // NeoForge moves the renderItem() call out of renderSlot() into renderSlotContents()
    // so we need a platform-specific mixin to correctly target it
    @ModifyArg(method = "renderSlotContents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;III)V"), index = 0)
    private ItemStack hallucinateItemInSlot(ItemStack original) {
        return HierophanticsClient.hallucinateItem(original);
    }
}
