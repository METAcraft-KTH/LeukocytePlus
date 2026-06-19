package nu.metacraft.leukocyte_plus.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SulfurCubeArchetype;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.level.Level;
import nu.metacraft.leukocyte_plus.EventHelper;
import nu.metacraft.leukocyte_plus.events.ExplosionEvents;
import nu.metacraft.leukocyte_plus.events.FireEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Optional;

@Mixin(SulfurCube.class)
public abstract class SulfurCubeMixin extends AbstractCubeMob {

	protected SulfurCubeMixin(EntityType<? extends AbstractCubeMob> type, Level level) {
		super(type, level);
	}

	@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
	@Shadow
	private Optional<SulfurCubeArchetype.ExplosionData> explosionData;

	@Shadow
	@Final
	private static EntityDataAccessor<Integer> MAX_FUSE;

	@ModifyArg(
			method = "tickFuse",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/level/ServerLevel;explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)V"
			)
	)
	public Level.ExplosionInteraction replaceSourceType(Level.ExplosionInteraction explosionInteraction) {
		@SuppressWarnings("OptionalGetWithoutIsPresent")
		var actualMaxFuse = this.explosionData.get().fuse();
		var currentMaxFuse = entityData.get(MAX_FUSE);
		return EventHelper.getSourceType(
				explosionInteraction,
				currentMaxFuse >= actualMaxFuse ? ExplosionEvents.SULFUR_CUBE_EXPLOSION_FUSE : ExplosionEvents.SULFUR_CUBE_EXPLOSION_INSTANT,
				this, null
		);
	}

	@Definition(id = "causesFire", method = "Lnet/minecraft/world/entity/SulfurCubeArchetype$ExplosionData;causesFire()Z")
	@Expression("?.causesFire()")
	@ModifyExpressionValue(
			method = "tickFuse",
			at = @At("MIXINEXTRAS:EXPRESSION")
	)
	public boolean setCreateFire(boolean createFire) {
		if (createFire) {
			return EventHelper.shouldPlaceFire(
					true, FireEvents.SULFUR_CUBE_EXPLOSION, this, null
			);
		} else {
			return false;
		}
	}

}
