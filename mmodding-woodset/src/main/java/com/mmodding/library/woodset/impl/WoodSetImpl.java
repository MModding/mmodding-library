package com.mmodding.library.woodset.impl;

import com.mmodding.library.block.api.catalog.AdvancedLeavesBlock;
import com.mmodding.library.block.api.util.BlockFactory;
import com.mmodding.library.block.api.wrapper.BlockRelatives;
import com.mmodding.library.java.api.function.AutoMapper;
import com.mmodding.library.woodset.api.WoodSet;
import com.mmodding.library.woodset.api.WoodSetSettings;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Function;

@ApiStatus.Internal
public class WoodSetImpl implements WoodSet {

	private final Identifier identifier;
	private final WoodType type;

	private final Block log;
	private final Block wood;
	private final Block strippedLog;
	private final Block strippedWood;
	private final TagKey<Block> logsBlockTag;
	private final TagKey<Item> logsItemTag;
	private final Block leaves;
	private final Block sapling;
	private final Block pottedSapling;

	private final BlockRelatives plankRelatives;
	private final Block hangingSign;
	private final Block wallHangingSign;
	private final Block shelf;
	private final EntityType<? extends AbstractBoat> boatEntityType;
	private final EntityType<? extends AbstractChestBoat> chestBoatEntityType;
	private final Item boatItem;
	private final Item chestBoatItem;

	private final WoodSetSettings settings;

	public WoodSetImpl(String namespace, String name, WoodTypeBuilder woodTypeBuilder, BlockSetTypeBuilder setTypeBuilder, String logName, BlockFactory<? extends RotatedPillarBlock> normalLogFactory, BlockFactory<? extends RotatedPillarBlock> strippedLogFactory, String woodName, BlockFactory<? extends RotatedPillarBlock> normalWoodFactory, BlockFactory<? extends RotatedPillarBlock> strippedWoodFactory, ResourceKey<BlockSoundSet> woodSoundSet, BlockFactory<? extends AdvancedLeavesBlock> leavesFactory, ResourceKey<BlockSoundSet> leavesSoundSet, TreeGrower grower, ResourceKey<BlockSoundSet> saplingSoundSet, BoatFactory boatFactory, ChestBoatFactory chestBoatFactory, AutoMapper<BlockBehaviour.Properties> patch, WoodSetSettings settings) {
		this.identifier = Identifier.fromNamespaceAndPath(namespace, name);
		this.type = woodTypeBuilder.build(this.identifier, setTypeBuilder.build());
		this.log = this.registerBlock("_" + logName, normalLogFactory, properties -> patch.map(properties.sound(woodSoundSet))).registerItem();
		this.wood = this.registerBlock("_" + woodName, normalWoodFactory, properties -> patch.map(properties.sound(woodSoundSet))).registerItem();
		this.strippedLog = this.registerBlock("stripped_", "_" + logName, strippedLogFactory, properties -> patch.map(properties.sound(woodSoundSet))).registerItem();
		this.strippedWood = this.registerBlock("stripped_", "_" + woodName, strippedWoodFactory, properties -> patch.map(properties.sound(woodSoundSet))).registerItem();
		BlockTransformerHelper.registerStripping(this.log, this.strippedLog);
		BlockTransformerHelper.registerStripping(this.wood, this.strippedWood);
		this.logsBlockTag = TagKey.create(Registries.BLOCK, this.identifier.withPath(path -> path + "_logs"));
		this.logsItemTag = TagKey.create(Registries.ITEM, this.identifier.withPath(path -> path + "_logs"));
		this.leaves = this.registerBlock("_leaves", leavesFactory, _ -> patch.map(Blocks.leavesProperties(leavesSoundSet))).registerItem();
		BlockBehaviour.Properties saplingSettings = BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(saplingSoundSet).pushReaction(PushReaction.POPPED);
		this.sapling = this.registerBlock("_sapling", properties -> new SaplingBlock(grower, properties), _ -> patch.map(saplingSettings)).registerItem();
		this.pottedSapling = this.registerBlock("potted_", "_sapling", properties -> new FlowerPotBlock(this.sapling, properties), patch);
		this.plankRelatives = BlockRelatives.registerPlanks(this.identifier, this.type, patch);
		this.hangingSign = this.registerBlock("_hanging_sign", properties -> new CeilingHangingSignBlock(this.type, properties), patch);
		this.wallHangingSign = this.registerBlock("_hanging_sign_wall", properties -> new WallHangingSignBlock(this.type, properties), properties -> patch.map(properties).overrideDescription(this.hangingSign.getDescriptionId()).overrideLootTable(this.hangingSign.getLootTable()));
		this.hangingSign.registerItem((block, properties) -> new HangingSignItem(block, this.wallHangingSign, properties), new Item.Properties().stacksTo(16));
		BlockEntityTypes.HANGING_SIGN.addValidBlock(this.hangingSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(this.wallHangingSign);
		this.shelf = this.registerBlock("_shelf", ShelfBlock::new, properties -> patch.map(properties.sound(BlockSoundSets.SHELF))).registerItem();
		BlockEntityTypes.SHELF.addValidBlock(this.shelf);
		this.boatEntityType = this.registerEntityType("_boat", EntityType.Builder.of(boatFactory.make(this::getBoatItem), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
		this.chestBoatEntityType = this.registerEntityType("_chest_boat", EntityType.Builder.of(chestBoatFactory.make(this::getChestBoatItem), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
		this.boatItem = this.registerItem("_boat", BoatItem::new, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).stacksTo(1).spawns(this.boatEntityType).dispensed(DispenseBehaviorIds.BOAT));
		this.chestBoatItem = this.registerItem("_chest_boat", BoatItem::new, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).stacksTo(1).spawns(this.chestBoatEntityType).dispensed(DispenseBehaviorIds.BOAT));
		this.settings = settings;
	}

	private <T extends Block> Block registerBlock(String suffix, BlockFactory<T> factory, AutoMapper<BlockBehaviour.Properties> patch) {
		return this.registerBlock("", suffix, factory, patch);
	}

	private <T extends Block> Block registerBlock(String prefix, String suffix, BlockFactory<T> factory, AutoMapper<BlockBehaviour.Properties> patch) {
		Block.Properties properties = patch.map(Block.Properties.of().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
		return Blocks.register(ResourceKey.create(Registries.BLOCK, this.identifier.withPath(path -> prefix + path + suffix)), factory::make, properties);
	}

	private Item registerItem(String suffix, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, this.identifier.withPath(path -> path + suffix));
		return Items.registerItem(key, factory, properties);
	}

	private <T extends Entity> EntityType<T> registerEntityType(String suffix, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, this.identifier.withPath(path -> path + suffix));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	@Override
	public Identifier getIdentifier() {
		return this.identifier;
	}

	@Override
	public WoodType getWoodType() {
		return this.type;
	}

	@Override
	public Block getLog() {
		return this.log;
	}

	@Override
	public Block getWood() {
		return this.wood;
	}

	@Override
	public Block getStrippedLog() {
		return this.strippedLog;
	}

	@Override
	public Block getStrippedWood() {
		return this.strippedWood;
	}

	@Override
	public TagKey<Block> getLogsBlockTag() {
		return this.logsBlockTag;
	}

	@Override
	public TagKey<Item> getLogsItemTag() {
		return this.logsItemTag;
	}

	@Override
	public Block getLeaves() {
		return this.leaves;
	}

	@Override
	public Block getSapling() {
		return this.sapling;
	}

	@Override
	public Block getPottedSapling() {
		return this.pottedSapling;
	}

	@Override
	public BlockRelatives getPlankRelatives() {
		return this.plankRelatives;
	}

	@Override
	public Block getHangingSign() {
		return this.hangingSign;
	}

	@Override
	public Block getWallHangingSign() {
		return this.wallHangingSign;
	}

	@Override
	public Block getShelf() {
		return this.shelf;
	}

	@Override
	public EntityType<? extends AbstractBoat> getBoatEntityType() {
		return this.boatEntityType;
	}

	@Override
	public EntityType<? extends AbstractChestBoat> getChestBoatEntityType() {
		return this.chestBoatEntityType;
	}

	@Override
	public Item getBoatItem() {
		return this.boatItem;
	}

	@Override
	public Item getChestBoatItem() {
		return this.chestBoatItem;
	}

	@Override
	public WoodSetSettings getSettings() {
		return this.settings;
	}
}
