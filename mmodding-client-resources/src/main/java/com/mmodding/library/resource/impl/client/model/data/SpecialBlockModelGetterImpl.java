package com.mmodding.library.resource.impl.client.model.data;

import com.mmodding.library.rendering.api.client.block.SpecialBlockRenderState;
import com.mmodding.library.rendering.api.client.model.SimpleSpecialBlockModel;
import com.mmodding.library.resource.api.client.model.data.DataDrivenModelEvents;
import net.minecraft.resources.Identifier;

import java.util.Map;

public class SpecialBlockModelGetterImpl implements DataDrivenModelEvents.FinalizeSpecialBlockModels.ModelGetter {

	private final Map<Identifier, SimpleSpecialBlockModel<? extends SpecialBlockRenderState>> models;

	public SpecialBlockModelGetterImpl(Map<Identifier, SimpleSpecialBlockModel<? extends SpecialBlockRenderState>> models) {
		this.models = models;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <S extends SpecialBlockRenderState> SimpleSpecialBlockModel<S> getModel(Identifier identifier) {
		if (!this.models.containsKey(identifier)) throw new IllegalArgumentException("Missing data-driven block entity model: " + identifier);
		return (SimpleSpecialBlockModel<S>) this.models.get(identifier);
	}
}
