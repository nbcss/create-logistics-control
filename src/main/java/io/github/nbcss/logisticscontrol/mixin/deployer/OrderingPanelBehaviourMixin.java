package io.github.nbcss.logisticscontrol.mixin.deployer;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.nbcss.logisticscontrol.filter.FilterPlan;
import io.github.nbcss.logisticscontrol.filter.fluid.FilterManifestItem;
import io.github.nbcss.logisticscontrol.order.PlanScope;
import net.liukrast.deployer.lib.logistics.board.OrderingPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.StockPanelBehaviour;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * A Fluid Gauge's requests carry its fluid, as a Factory Gauge's carry its item. Deployer's gauges have their own
 * {@code tickRequests}, and their {@code getFilter} is always empty.
 */
@Pseudo
@Mixin(value = OrderingPanelBehaviour.class, remap = false)
public abstract class OrderingPanelBehaviourMixin {

    @WrapMethod(method = "tickRequests")
    private void clc$scopePanelFilter(Operation<Void> original) {
        ItemStack filter = (Object) this instanceof StockPanelBehaviour<?, ?> panel
            && panel.getStack() instanceof FluidStack fluid ? FilterManifestItem.of(fluid) : ItemStack.EMPTY;
        PlanScope.run(FilterPlan.single(filter), original::call);
    }
}
