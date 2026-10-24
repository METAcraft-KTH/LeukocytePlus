package nu.metacraft.leukocyte_plus.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StrawBedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import xyz.nucleoid.stimuli.Stimuli;
import xyz.nucleoid.stimuli.event.EventResult;
import xyz.nucleoid.stimuli.event.block.BlockBreakEvent;

@Mixin(StrawBedBlock.class)
public class StrawBedBlockMixin {

	@Unique
	private boolean shouldDestroy(ServerPlayer player, ServerLevel level, BlockPos pos) {
		try (var invokers = Stimuli.select().forEntity(player)) {
			var result = invokers.get(BlockBreakEvent.EVENT).onBreak(player, level, pos);
			return result != EventResult.DENY;
		}
	}

	@WrapWithCondition(
			method = "destroyOnUse",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/block/StrawBedBlock;destroyBed(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"
			)
	)
	private boolean destroyBed(
			StrawBedBlock instance, Level level, BlockPos pos,
			@Local(argsOnly = true, name = "player") Player player
	) {
		if (player instanceof ServerPlayer sp && level instanceof ServerLevel sl) {
			return shouldDestroy(sp, sl, pos);
		}
		return true;
	}

	@WrapWithCondition(
			method = "destroyOnLeave",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/block/StrawBedBlock;destroyBed(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"
			)
	)
	private boolean destroyBed(
			StrawBedBlock instance, Level level, BlockPos pos
	) {
		var player = level.players().stream().filter(
				p -> p.getSleepingPos().map(sleepPos -> sleepPos.equals(pos)).orElse(false)
		).findAny().orElse(null);
		if (player instanceof ServerPlayer sp && level instanceof ServerLevel sl) {
			return shouldDestroy(sp, sl, pos);
		}
		return true;
	}

}
