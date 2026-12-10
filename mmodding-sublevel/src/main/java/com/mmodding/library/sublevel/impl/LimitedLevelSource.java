package com.mmodding.library.sublevel.impl;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class LimitedLevelSource extends ChunkGenerator {

	private final ChunkGenerator delegate;
	private final int squareChunkRadius;
	private final ChunkPos centerPos;

	public LimitedLevelSource(ChunkGenerator delegate, int squareChunkRadius, ChunkPos centerPos) {
		super(delegate.getBiomeSource(), delegate.generationSettingsGetter);
		this.delegate = delegate;
		this.squareChunkRadius = squareChunkRadius;
		this.centerPos = centerPos;
	}

	private boolean isInBounds(ChunkAccess chunk) {
		int x = chunk.getPos().x() - this.centerPos.x(); if (x > 0) x += 1;
		int z = chunk.getPos().z() - this.centerPos.z(); if (z > 0) z += 1;
		return Math.abs(x) <= this.squareChunkRadius && Math.abs(z) <= this.squareChunkRadius;
	}

	@Override
	public MapCodec<? extends ChunkGenerator> codec() {
		return this.delegate.codec();
	}

	@Override
	public void spawnOriginalMobs(WorldGenRegion worldGenRegion) {
		this.delegate.spawnOriginalMobs(worldGenRegion);
	}

	@Override
	public int getGenDepth() {
		return this.delegate.getGenDepth();
	}

	@Override
	public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState, StructureManager structureManager, @Nullable WorldGenRegion carverBiomeRegion, Set<Holder<Biome>> possibleBiomes) {
		if (this.isInBounds(chunk)) {
			return this.delegate.buildTerrain(chunk, blender, randomState, structureManager, carverBiomeRegion, possibleBiomes);
		}
		else {
			return CompletableFuture.completedFuture(chunk);
		}
	}

	@Override
	public CompletableFuture<ChunkAccess> createStructures(HolderGetter.Provider registryAccess, ChunkGeneratorStructureState state, StructureManager structureManager, ChunkAccess centerChunk, StructureTemplateManager structureTemplateManager, ResourceKey<Level> level) {
		if (this.isInBounds(centerChunk)) {
			return this.delegate.createStructures(registryAccess, state, structureManager, centerChunk, structureTemplateManager, level);
		}
		else {
			return CompletableFuture.completedFuture(centerChunk);
		}
	}

	@Override
	public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
		if (this.isInBounds(chunk)) {
			this.delegate.applyBiomeDecoration(level, chunk, structureManager);
		}
	}

	@Override
	public int getSeaLevel() {
		return this.delegate.getSeaLevel();
	}

	@Override
	public int getMinY() {
		return this.delegate.getMinY();
	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
		return this.delegate.getBaseColumn(x, z, heightAccessor, randomState);
	}

	@Override
	public void addDebugScreenInfo(BiConsumer<String, String> addFact, RandomState randomState, BlockPos feetPos, SamplerContext samplerContext) {
		this.delegate.addDebugScreenInfo(addFact, randomState, feetPos, samplerContext);
	}

	public ChunkGenerator getDelegate() {
		return this.delegate;
	}
}
