package io.github.nbcss.logisticscontrol.mixin.create;

import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import io.github.nbcss.logisticscontrol.order.client.PlanSender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Sends the plan of a JEI order just before the screen sends its order packet.
 */
@Mixin(value = StockKeeperRequestScreen.class, remap = false)
public abstract class StockKeeperScreenMixin {

    @Shadow boolean encodeRequester;

    @ModifyArg(method = "sendIt", require = 1, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/stockTicker/PackageOrderRequestPacket;<init>(Lnet/minecraft/core/BlockPos;Lcom/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts;Ljava/lang/String;Z)V"))
    private PackageOrderWithCrafts clc$sendPlan(PackageOrderWithCrafts order) {
        if (encodeRequester) return order;
        StockKeeperRequestScreen self = (StockKeeperRequestScreen) (Object) this;
        PlanSender.beforeOrder(order, self.addressBox.getValue(), self.itemsToOrder, self.recipesToOrder);
        return order;
    }
}
