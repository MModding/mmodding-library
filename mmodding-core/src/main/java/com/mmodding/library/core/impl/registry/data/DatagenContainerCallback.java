package com.mmodding.library.core.impl.registry.data;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;

import java.util.List;

public interface DatagenContainerCallback {

	Event<DatagenContainerCallback> EVENT = EventFactory.create(DatagenContainerCallback.class);

	void modifyContainers(List<EntrypointContainer<DataGeneratorEntrypoint>> containers);
}
