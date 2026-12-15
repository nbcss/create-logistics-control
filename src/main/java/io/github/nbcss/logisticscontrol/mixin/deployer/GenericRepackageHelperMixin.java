package io.github.nbcss.logisticscontrol.mixin.deployer;

import com.simibubi.create.content.logistics.BigItemStack;
import io.github.nbcss.logisticscontrol.packaging.RepackPostProcessor;
import net.liukrast.deployer.lib.logistics.packager.GenericRepackageHelper;
import net.liukrast.deployer.lib.logistics.packager.StockInventoryType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

/** The Re-Packager rebuilds Deployer's package types with this helper, from scratch: put the order's filter back on. */
@Pseudo
@Mixin(value = GenericRepackageHelper.class, remap = false)
public abstract class GenericRepackageHelperMixin {

    @Shadow protected Map<StockInventoryType<?, ?, ?>, Map<Integer, List<ItemStack>>> collectedPackages;

    @Inject(method = "repack", at = @At("RETURN"))
    private void clc$labelRebuilt(StockInventoryType<?, ?, ?> type, int orderId, RandomSource random,
            CallbackInfoReturnable<List<BigItemStack>> cir) {
        Map<Integer, List<ItemStack>> orders = collectedPackages.get(type);
        List<ItemStack> inputs = orders == null ? null : orders.get(orderId);
        if (inputs != null) RepackPostProcessor.labelUnsplit(cir.getReturnValue(), inputs);
    }
}
