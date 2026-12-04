package nu.metacraft.leukocyte_plus.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import nu.metacraft.leukocyte_plus.EventHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public class PistonBaseBlockMixin {

	@Inject(
		method = "triggerEvent",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;setValue(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;",
			ordinal = 0
		),
		cancellable = true
	)
	private void preventPistonItself(
			BlockState state, Level level, BlockPos pos, int b0, int b1, CallbackInfoReturnable<Boolean> cir,
			@Local(name = "direction") Direction direction
	) {
		if (EventHelper.preventPistonMove(level, pos) || EventHelper.preventPistonMove(level, pos.relative(direction))) {
			cir.setReturnValue(false);
		}
	}

	@Inject(
		method = "isPushable",
		at = @At("HEAD"),
		cancellable = true
	)
	private static void isPushable(
			BlockState state, Level level, BlockPos pos, Direction direction,
			boolean allowDestroyable, Direction connectionDirection, CallbackInfoReturnable<Boolean> cir
	) {
		var offset = pos.relative(direction);
		if (EventHelper.preventPistonMove(level, pos) || EventHelper.preventPistonMove(level, offset)) {
			if (level instanceof ServerLevel sl) {
				sl.getChunkSource().chunkMap.getPlayers(ChunkPos.containing(pos), false).forEach(player -> {
					player.connection.send(
							new ClientboundBlockUpdatePacket(pos.immutable(), Blocks.OBSIDIAN.defaultBlockState())
					);
				});
				sl.getServer().schedule(sl.getServer().wrapRunnable(() -> {
					sl.getChunkSource().chunkMap.getPlayers(ChunkPos.containing(pos), false).forEach(player -> {
						player.connection.send(
								new ClientboundBlockUpdatePacket(pos.immutable(), state)
						);
					});
				}));
			}
			cir.setReturnValue(false);
		}
	}

}
