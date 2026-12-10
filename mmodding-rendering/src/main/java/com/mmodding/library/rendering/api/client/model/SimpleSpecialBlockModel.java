package com.mmodding.library.rendering.api.client.model;

import com.mmodding.library.rendering.api.client.block.SpecialBlockRenderState;
import com.mmodding.library.rendering.api.client.block.SpecialBlockRendererProvider;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class SimpleSpecialBlockModel<S extends SpecialBlockRenderState> extends Model<S> {

	public SimpleSpecialBlockModel(ModelLayerLocation location, SpecialBlockRendererProvider.Context context) {
		this(context.bakeLayer(location));
	}

	public SimpleSpecialBlockModel(ModelPart root) {
		super(root, RenderTypes::entityCutoutCull);
	}
}
