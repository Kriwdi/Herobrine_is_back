package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.item.NulliteTools;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A nullit csákány és balta a felvett tapasztalatból javul (beépített "Mending"). */
@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
	@Inject(method = "repairPlayerItems", at = @At("HEAD"), cancellable = true)
	private void herobrine$nulliteRepair(ServerPlayer player, int amount, CallbackInfoReturnable<Integer> cir) {
		int remaining = NulliteTools.repairWithXp(player, amount);
		if (remaining != amount) cir.setReturnValue(remaining);
	}
}
