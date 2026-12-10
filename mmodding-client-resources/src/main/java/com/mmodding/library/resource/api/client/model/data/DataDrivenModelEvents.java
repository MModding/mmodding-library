package com.mmodding.library.resource.api.client.model.data;

import com.mmodding.library.core.api.MModdingLibrary;
import com.mmodding.library.rendering.api.client.block.SpecialBlockRenderState;
import com.mmodding.library.rendering.api.client.model.SimpleBlockEntityModel;
import com.mmodding.library.rendering.api.client.model.SimpleEntityModel;
import com.mmodding.library.rendering.api.client.model.SimpleSpecialBlockModel;
import dev.yumi.commons.event.Event;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

/**
 * Events allowing to interact with the loading of data driven model resources.
 */
public final class DataDrivenModelEvents {

	private DataDrivenModelEvents() {}

	/**
	 * @see FinalizeEntityModels#execute(FinalizeEntityModels.ModelGetter)
	 */
	public static final Event<Identifier, FinalizeEntityModels> FINALIZE_ENTITY_MODELS = MModdingLibrary.getEventManager().create(FinalizeEntityModels.class);

	/**
	 * @see FinalizeBlockEntityModels#execute(FinalizeBlockEntityModels.ModelGetter)
	 */
	public static final Event<Identifier, FinalizeBlockEntityModels> FINALIZE_BLOCK_ENTITY_MODELS = MModdingLibrary.getEventManager().create(FinalizeBlockEntityModels.class);

	/**
	 * @see FinalizeSpecialBlockModels#execute(FinalizeSpecialBlockModels.ModelGetter)
	 */
	public static final Event<Identifier, FinalizeSpecialBlockModels> FINALIZE_SPECIAL_BLOCK_MODELS = MModdingLibrary.getEventManager().create(FinalizeSpecialBlockModels.class);

	@FunctionalInterface
	public interface FinalizeEntityModels {

		void execute(ModelGetter models);

		@ApiStatus.NonExtendable
		interface ModelGetter {

			<S extends EntityRenderState> SimpleEntityModel<S> getModel(Identifier identifier);
		}
	}

	@FunctionalInterface
	public interface FinalizeBlockEntityModels {

		void execute(ModelGetter models);

		@ApiStatus.NonExtendable
		interface ModelGetter {

			<S extends BlockEntityRenderState> SimpleBlockEntityModel<S> getModel(Identifier identifier);
		}
	}

	@FunctionalInterface
	public interface FinalizeSpecialBlockModels {

		void execute(ModelGetter models);

		@ApiStatus.NonExtendable
		interface ModelGetter {

			<S extends SpecialBlockRenderState> SimpleSpecialBlockModel<S> getModel(Identifier identifier);
		}
	}
}
