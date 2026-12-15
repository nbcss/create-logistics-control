package io.github.nbcss.logisticscontrol.mixin.deployer;

import io.github.nbcss.logisticscontrol.packaging.PackageStamper;
import net.liukrast.deployer.lib.logistics.packager.GenericPackageItem;
import net.liukrast.deployer.lib.logistics.packager.StockInventoryType;
import net.liukrast.deployer.lib.logistics.stockTicker.GenericOrderContained;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Deployer's packagers (Create: Repackaged's bottles and batteries) give their packages the order id here instead of in
 * {@code PackageItem.setOrder}.
 */
@Pseudo
@Mixin(value = GenericPackageItem.class, remap = false)
public abstract class GenericPackageItemMixin {

    @Inject(method = "setOrder", at = @At("TAIL"))
    private static void clc$stampFilter(StockInventoryType<?, ?, ?> type, ItemStack box, int orderId, int linkIndex,
            boolean isFinalLink, int fragmentIndex, boolean isFinal, GenericOrderContained<?> orderContext,
            CallbackInfo ci) {
        PackageStamper.onOrderSet(box, orderId);
    }
}
