package io.github.nbcss.logisticscontrol.mixin.deployer;

import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import io.github.nbcss.logisticscontrol.link.FilterApplier;
import net.liukrast.deployer.lib.logistics.packager.AbstractPackagerBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Filter Link on Deployer's packagers (Create: Repackaged's Fluid Packager and Battery Charger), which reimplement
 * {@code unwrapBox} without calling {@code super}.
 */
@Pseudo
@Mixin(value = AbstractPackagerBlockEntity.class, remap = false)
public abstract class AbstractPackagerUnwrapMixin {

    @Inject(method = "unwrapBox", at = @At("RETURN"))
    private void clc$applyFilterOnUnwrap(ItemStack box, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        if (simulate || !Boolean.TRUE.equals(cir.getReturnValue())) return;
        FilterApplier.applyFromBox((PackagerBlockEntity) (Object) this, box);   // does nothing on the client
    }
}
