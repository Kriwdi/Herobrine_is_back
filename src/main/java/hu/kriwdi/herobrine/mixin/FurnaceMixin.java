package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.darkness.DarkGear;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A Sötétség ércei (#herobrine:needs_ashcoal) csak hamuszénnel olvaszthatók: ha a tüzelő nem hamuszén,
 * a kemence megáll (a tűz sem fogy).
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public class FurnaceMixin {
	@Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
	private static void herobrine$needsAshcoal(net.minecraft.server.level.ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
		ItemStack input = furnace.getItem(0);
		if (input.isEmpty() || !input.is(hu.kriwdi.herobrine.darkness.Darkness.NEEDS_ASHCOAL)) return;
		ItemStack fuel = furnace.getItem(1);
		if (!fuel.is(DarkGear.ASHCOAL) && !fuel.is(hu.kriwdi.herobrine.darkness.DarkBlocks.ASHCOAL_BLOCK.asItem())) ci.cancel();
	}
}
