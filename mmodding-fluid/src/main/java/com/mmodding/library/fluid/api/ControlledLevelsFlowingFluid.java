package com.mmodding.library.fluid.api;

import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * Allow users to use another levels int property.
 */
public abstract class ControlledLevelsFlowingFluid extends FlowingFluid {

	private final IntegerProperty levels;
	private final int maxLevel;

	public ControlledLevelsFlowingFluid(Fluid.Properties properties) {
		this(BlockStateProperties.LEVEL_FLOWING, properties);
	}

	public ControlledLevelsFlowingFluid(IntegerProperty levels, Fluid.Properties properties) {
		this.levels = levels;
		this.maxLevel = levels.getPossibleValues().stream().max(Integer::compare).orElseThrow();
		super(properties); // Fields need to receive their values before super-call.
	}

	@Override
	protected FluidState makeDefaultState(FluidState state) {
		return state.setValue(SOURCE, true).setValue(LEVEL, this.maxLevel);
	}

	@Override
	protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
		builder.add(SOURCE, this.levels);
	}
}
