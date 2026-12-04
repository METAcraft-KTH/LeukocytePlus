package nu.metacraft.leukocyte_plus.events;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import xyz.nucleoid.stimuli.event.EventResult;
import xyz.nucleoid.stimuli.event.StimulusEvent;

public interface PistonEvent {

	StimulusEvent<PistonEvent> EVENT = StimulusEvent.create(PistonEvent.class, ctx -> (level, blockPos) -> {
		try {
			for (var listener : ctx.getListeners()) {
				var result = listener.move(level, blockPos);
				if (result != EventResult.PASS) {
					return result;
				}
			}
		} catch (Throwable t) {
			ctx.handleException(t);
		}
		return EventResult.PASS;
	});

	EventResult move(Level level, BlockPos pos);

}
