package io.github.nbcss.logisticscontrol.mixin.deployer;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import io.github.nbcss.logisticscontrol.order.Dispatch;
import net.liukrast.deployer.lib.logistics.packager.AbstractPackagerBlockEntity;
import net.liukrast.deployer.lib.logistics.packager.GenericPackagingRequest;
import net.liukrast.deployer.lib.logistics.packager.IdentifiedContainer;
import net.liukrast.deployer.lib.logistics.packager.StockInventoryType;
import net.liukrast.deployer.lib.logistics.packagerLink.LogisticsGenericManager;
import net.liukrast.deployer.lib.logistics.stockTicker.GenericOrderContained;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Map;
import java.util.UUID;
import java.util.function.IntSupplier;

/** Deployer's dispatch of everything that isn't an item (Create: Repackaged's fluids and energy). */
@Pseudo
@Mixin(value = LogisticsGenericManager.class, remap = false)
public abstract class LogisticsGenericManagerMixin {

    /**
     * A ticker order: an item part sent through Create's dispatch, then one part per other type, possibly with no items
     * at all. The plan is claimed once, here, so every part gets it.
     */
    @WrapMethod(method = "broadcastAllPackageRequest")
    private static boolean clc$scopeOrderPlan(PackageOrderWithCrafts defaultOrder, UUID freqId,
            LogisticallyLinkedBehaviour.RequestType type,
            Map<StockInventoryType<?, ?, ?>, GenericOrderContained<?>> orders, String address,
            Operation<Boolean> original) {
        return Dispatch.withOrderPlan(defaultOrder, address,
            () -> original.call(defaultOrder, freqId, type, orders, address));
    }

    /** Ticker orders and gauges both get here; by now their plan is in scope. */
    @WrapMethod(method = "findPackagersForRequest")
    private static <K, V, H> Multimap<AbstractPackagerBlockEntity<K, V, H>, GenericPackagingRequest<V>> clc$assignPlan(
            StockInventoryType<K, V, H> type, UUID freqId, GenericOrderContained<V> order,
            IdentifiedContainer<H> ignoredHandler, String address, IntSupplier id,
            Operation<Multimap<AbstractPackagerBlockEntity<K, V, H>, GenericPackagingRequest<V>>> original) {
        Multimap<AbstractPackagerBlockEntity<K, V, H>, GenericPackagingRequest<V>> requests =
            original.call(type, freqId, order, ignoredHandler, address, id);
        Dispatch.onScopedPackagersFound(
            requests.values().stream().map(GenericPackagingRequest::orderId).distinct().toList());
        return requests;
    }
}
