package com.mmodding.library.resource.impl.client.model.data;

import com.mmodding.library.core.api.serialization.MModdingCodecs;
import com.mmodding.library.rendering.api.client.block.SpecialBlockRenderState;
import com.mmodding.library.rendering.api.client.model.SimpleSpecialBlockModel;
import com.mmodding.library.resource.api.client.model.data.DataDrivenModelEvents;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public class SpecialBlockModelReloader extends SimpleJsonResourceReloadListener<LayerDefinition> {

	public static final SpecialBlockModelReloader INSTANCE = new SpecialBlockModelReloader(FileToIdConverter.json("mmodding/models/block_entity"));

	private final Map<Identifier, SimpleSpecialBlockModel<? extends SpecialBlockRenderState>> models = new Object2ObjectOpenHashMap<>();

	protected SpecialBlockModelReloader(FileToIdConverter lister) {
		super(MModdingCodecs.decodeOnly(LayerDefinitionDecoders.LAYER_DEFINITION_DECODER), lister);
	}

	@Override
	protected void apply(Map<Identifier, LayerDefinition> preparations, ResourceManager manager, ProfilerFiller profiler) {
		this.models.clear();
		preparations.forEach((identifier, definition) -> this.models.put(identifier, new SimpleSpecialBlockModel<>(definition.bakeRoot())));
		DataDrivenModelEvents.FINALIZE_SPECIAL_BLOCK_MODELS.invoker().execute(new SpecialBlockModelGetterImpl(this.models));
	}
}
