package com.mmodding.library.fluid.test;

import com.mmodding.library.core.api.AdvancedContainer;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;

public class FluidTests {

	public static final FlowingFluid COOL_FLUID = new CoolFluid(CoolFluid.STAGES, Fluid.Properties.of());

	public FluidTests(AdvancedContainer mod) {}
}
