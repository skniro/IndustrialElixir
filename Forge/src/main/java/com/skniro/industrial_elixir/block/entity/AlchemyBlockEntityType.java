package com.skniro.industrial_elixir.block.entity;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.block.GrowableOresBlocks;
import com.skniro.industrial_elixir.block.entity.cable.CableBlockEntity;
import com.skniro.industrial_elixir.block.entity.energybox.ChargePadBlockEntity;
import com.skniro.industrial_elixir.block.entity.energybox.EnergyBoxBlockEntity;
import com.skniro.industrial_elixir.block.entity.generator.heat.ElectricHeaterBlockEntity;
import com.skniro.industrial_elixir.block.entity.generator.heat.SolidFuelHeaterEntity;
import com.skniro.industrial_elixir.block.entity.machine.fluid.*;
import com.skniro.industrial_elixir.block.entity.container.fluid.FluidTankBlockEntity;
import com.skniro.industrial_elixir.block.entity.generator.CoalGeneratorBlockEntity;
import com.skniro.industrial_elixir.block.entity.generator.FluidGeneratorEntity;
import com.skniro.industrial_elixir.block.entity.generator.GeneratorSolarPanelBlockEntity;
import com.skniro.industrial_elixir.block.entity.generator.GeneratorWindMillBlockEntity;
import com.skniro.industrial_elixir.block.entity.generator.NuclearReactorBlockEntity;
import com.skniro.industrial_elixir.block.entity.generator.SacredGeneratorBlockEntity;
import com.skniro.industrial_elixir.block.entity.machine.*;
import com.skniro.industrial_elixir.block.entity.machine.CropFarmBlockEntity;
import com.skniro.industrial_elixir.block.entity.machine.PatternStorageBlockEntity;
import com.skniro.industrial_elixir.block.entity.machine.heat.ModBlastFurnaceBlockEntity;
import com.skniro.industrial_elixir.block.entity.pipe.StoneFluidPipeBlockEntity;
import com.skniro.industrial_elixir.block.entity.pipe.WoodFluidPipeBlockEntity;
import com.skniro.industrial_elixir.energy.api.EnergyStorage;
import com.skniro.industrial_elixir.energy.heat.api.HeatStorage;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import com.skniro.industrial_elixir.api.capabilities.Capabilities;
import com.skniro.industrial_elixir.api.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;
import java.util.Set;


public class AlchemyBlockEntityType {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, IndustrialElixir.MOD_ID);

    public static final Supplier<BlockEntityType<Alchemyblockentity>> ALCHEMY_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("alchemy_block",
                    () -> new BlockEntityType<>(Alchemyblockentity::new, Set.of(GrowableOresBlocks.GrowableOres_Block.get())));

    public static final Supplier<BlockEntityType<CableBlockEntity>> CABLE =
            BLOCK_ENTITIES.register("cable",
                    () -> new BlockEntityType<>(CableBlockEntity::new,
                            Set.of(GrowableOresBlocks.COPPER_CABLE.get(),
                                    GrowableOresBlocks.TIN_CABLE.get(),
                                    GrowableOresBlocks.GOLD_CABLE.get(),
                                    GrowableOresBlocks.HV_CABLE.get(),
                                    GrowableOresBlocks.GLASSFIBER_CABLE.get(),
                                    GrowableOresBlocks.INSULATED_TIN_CABLE.get(),
                                    GrowableOresBlocks.INSULATED_COPPER_CABLE.get(),
                                    GrowableOresBlocks.INSULATED_GOLD_CABLE.get(),
                                    GrowableOresBlocks.INSULATED_HV_CABLE.get())));

    public static final Supplier<BlockEntityType<CoalGeneratorBlockEntity>> COAL_GENERATOR_BE =
            BLOCK_ENTITIES.register("coal_generator_be",
                    () -> new BlockEntityType<>(CoalGeneratorBlockEntity::new, Set.of(GrowableOresBlocks.COAL_GENERATOR.get())));

    public static final Supplier<BlockEntityType<NuclearReactorBlockEntity>> NUCLEAR_REACTOR_BE =
            BLOCK_ENTITIES.register("nuclear_reactor_be",
                    () -> new BlockEntityType<>(NuclearReactorBlockEntity::new, Set.of(GrowableOresBlocks.NUCLEAR_REACTOR.get())));

    public static final Supplier<BlockEntityType<MaceratorEntity>> Macerator_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("macerator_block",
                    () -> new BlockEntityType<>(MaceratorEntity::new, Set.of(GrowableOresBlocks.Macerator_Block.get())));

    public static final Supplier<BlockEntityType<CompressorEntity>> Compressor_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("compressor_block",
                    () -> new BlockEntityType<>(CompressorEntity::new, Set.of(GrowableOresBlocks.Compressor_Block.get())));

    public static final Supplier<BlockEntityType<GeneratorWindMillBlockEntity>> GENERATOR_WIND_MILL_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("generator_wind_mill_be",
                    () -> new BlockEntityType<>(GeneratorWindMillBlockEntity::new, Set.of(GrowableOresBlocks.GENERATOR_Wind_Mill.get())));

    public static final Supplier<BlockEntityType<GeneratorSolarPanelBlockEntity>> GENERATOR_SOLAR_PANEL_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("generator_solar_panel_be",
                    () -> new BlockEntityType<>(GeneratorSolarPanelBlockEntity::new,
                            Set.of(GrowableOresBlocks.GENERATOR_SolarPanel.get(),
                                    GrowableOresBlocks.GENERATOR_ADVANCED_SOLAR_PANEL.get(),
                                    GrowableOresBlocks.GENERATOR_HYBRID_SOLAR_PANEL.get(),
                                    GrowableOresBlocks.GENERATOR_QUANTUM_SOLAR_PANEL.get(),
                                    GrowableOresBlocks.GENERATOR_ULTIMATE_SOLAR_PANEL.get())));

    public static final Supplier<BlockEntityType<MetalFormerBlockEntity>> MetalFormer_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("generator_metal_former_be",
                    () -> new BlockEntityType<>(MetalFormerBlockEntity::new, Set.of(GrowableOresBlocks.MetalFormerBlock.get())));

    public static final Supplier<BlockEntityType<ChargePadBlockEntity>> ChargePad_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("charge_pad_be",
                    () -> new BlockEntityType<>(ChargePadBlockEntity::new,
                            Set.of(GrowableOresBlocks.ChargePad.get(),
                                    GrowableOresBlocks.CESU_CHARGE_PAD.get(),
                                    GrowableOresBlocks.MFE_CHARGE_PAD.get(),
                                    GrowableOresBlocks.MFSU_CHARGE_PAD.get())));

    public static final Supplier<BlockEntityType<EnergyBoxBlockEntity>> EnergyBox_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("energy_box_former_be",
                    () -> new BlockEntityType<>(EnergyBoxBlockEntity::new,
                            Set.of(GrowableOresBlocks.EnergyBox.get(),
                                    GrowableOresBlocks.CESU.get(),
                                    GrowableOresBlocks.MFE.get(),
                                    GrowableOresBlocks.MFSU.get())));

    public static final Supplier<BlockEntityType<MolecularTransformerBlockEntity>> MolecularTransformer_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("molecular_transformer_former_be",
                    () -> new BlockEntityType<>(MolecularTransformerBlockEntity::new, Set.of(GrowableOresBlocks.MolecularTransformerBlock.get())));

    public static final Supplier<BlockEntityType<ExtractorEntity>> Extractor_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("extractor_be",
                    () -> new BlockEntityType<>(ExtractorEntity::new, Set.of(GrowableOresBlocks.Extractor_Block.get())));

    public static final Supplier<BlockEntityType<IronFurnaceBlockEntity>> Iron_Furnace_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("iron_furnace_be",
                    () -> new BlockEntityType<>(IronFurnaceBlockEntity::new, Set.of(GrowableOresBlocks.Iron_Furnace_Block.get())));

    public static final Supplier<BlockEntityType<ElectricFurnaceEntity>> Electric_Furnace_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("electric_furnace_be",
                    () -> new BlockEntityType<>(ElectricFurnaceEntity::new, Set.of(GrowableOresBlocks.ElectricFurnace_Block.get())));

    public static final Supplier<BlockEntityType<InductionFurnaceEntity>> INDUCTION_FURNACE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("induction_furnace_be",
                    () -> new BlockEntityType<>(InductionFurnaceEntity::new, Set.of(GrowableOresBlocks.INDUCTION_FURNACE.get())));

    public static final Supplier<BlockEntityType<CuttingEntity>> Cutting_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("cutting_be",
                    () -> new BlockEntityType<>(CuttingEntity::new, Set.of(GrowableOresBlocks.CUTTING_Block.get())));

    public static final Supplier<BlockEntityType<RecyclerEntity>> Recycler_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("recycler_be",
                    () -> new BlockEntityType<>(RecyclerEntity::new, Set.of(GrowableOresBlocks.RECYCLER_Block.get())));

    public static final Supplier<BlockEntityType<StoneFluidPipeBlockEntity>> PIPE_Stone_Fluid_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("pipe_stone_fluid_be",
                    () -> new BlockEntityType<>(StoneFluidPipeBlockEntity::new, Set.of(GrowableOresBlocks.Pipe_Stone_Fluid_Block.get())));

    public static final Supplier<BlockEntityType<WoodFluidPipeBlockEntity>> PIPE_Wooden_Fluid_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("pipe_wooden_fluid_be",
                    () -> new BlockEntityType<>(WoodFluidPipeBlockEntity::new, Set.of(GrowableOresBlocks.Pipe_Wooden_Fluid_Block.get())));

    public static final Supplier<BlockEntityType<FluidTankBlockEntity>> FLUID_TANK_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("fluid_tank_be",
                    () -> new BlockEntityType<>(FluidTankBlockEntity::new, Set.of(GrowableOresBlocks.FLUID_TANK_BLOCK.get())));

    public static final Supplier<BlockEntityType<BrewReactorBlockEntity>> Brew_Reactor_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("brew_reactor_tank_be",
                    () -> new BlockEntityType<>(BrewReactorBlockEntity::new, Set.of(GrowableOresBlocks.Brew_Reactor_BLOCK.get())));

    public static final Supplier<BlockEntityType<OreWashingBlockEntity>> Ore_Washing_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("ore_washing_block_entity",
                    () -> new BlockEntityType<>(OreWashingBlockEntity::new, Set.of(GrowableOresBlocks.Ore_Washing_Block.get())));

    public static final Supplier<BlockEntityType<ElectricHeaterBlockEntity>> ELECTRIC_HEATER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("electric_heater_block_entity",
                    () -> new BlockEntityType<>(ElectricHeaterBlockEntity::new, Set.of(GrowableOresBlocks.Electric_Heater_Block.get())));

    public static final Supplier<BlockEntityType<SolidFuelHeaterEntity>> SOLID_FUEL_HEATER_BE =
            BLOCK_ENTITIES.register("solid_fuel_heater_be",
                    () -> new BlockEntityType<>(SolidFuelHeaterEntity::new, Set.of(GrowableOresBlocks.SOLID_FUEL_HEATER_GENERATOR.get())));

    public static final Supplier<BlockEntityType<MatterGeneratorEntity>> MATTER_GENERATOR_BE =
            BLOCK_ENTITIES.register("matter_generator_be",
                    () -> new BlockEntityType<>(MatterGeneratorEntity::new, Set.of(GrowableOresBlocks.MATTER_GENERATOR.get())));

    public static final Supplier<BlockEntityType<ModBlastFurnaceBlockEntity>> BLAST_FURNACE_BLOCK_ENTITY_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITIES.register("blast_furnace_block_entity",
                    () -> new BlockEntityType<>(ModBlastFurnaceBlockEntity::new, Set.of(GrowableOresBlocks.BLAST_FURNACE_BLOCK.get())));

    public static final Supplier<BlockEntityType<SacredGeneratorBlockEntity>> SACRED_GENERATOR_BE =
            BLOCK_ENTITIES.register("sacred_generator_be",
                    () -> new BlockEntityType<>(SacredGeneratorBlockEntity::new, Set.of(GrowableOresBlocks.SACRED_GENERATOR.get())));

    public static final Supplier<BlockEntityType<HeatCentrifugeEntity>> HEAT_CENTRIFUGE_BE =
            BLOCK_ENTITIES.register("heat_centrifuge_be",
                    () -> new BlockEntityType<>(HeatCentrifugeEntity::new, Set.of(GrowableOresBlocks.HEAT_CENTRIFUGE.get())));

    public static final Supplier<BlockEntityType<PatternStorageBlockEntity>> PATTERN_STORAGE_BE =
            BLOCK_ENTITIES.register("pattern_storage_be",
                    () -> new BlockEntityType<>(PatternStorageBlockEntity::new, Set.of(GrowableOresBlocks.PATTERN_STORAGE.get())));

    public static final Supplier<BlockEntityType<ReplicatorBlockEntity>> REPLICATOR_BE =
            BLOCK_ENTITIES.register("replicator_be",
                    () -> new BlockEntityType<>(ReplicatorBlockEntity::new, Set.of(GrowableOresBlocks.Replicator.get())));

    public static final Supplier<BlockEntityType<FluidGeneratorEntity>> FLUID_GENERATOR_BE =
            BLOCK_ENTITIES.register("fluid_generator_be",
                    () -> new BlockEntityType<>(FluidGeneratorEntity::new, Set.of(GrowableOresBlocks.FLUID_GENERATOR.get())));

    public static final Supplier<BlockEntityType<ChunkLoaderEntity>> CHUNK_LOADER_BE =
            BLOCK_ENTITIES.register("chunk_loader_be",
                    () -> new BlockEntityType<>(ChunkLoaderEntity::new, Set.of(GrowableOresBlocks.CHUNK_LOADER.get())));

    public static final Supplier<BlockEntityType<CoffeeMachineBlockEntity>> COFFEE_MACHINE_BLOCK_ENTITY_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITIES.register("coffee_machine_block_entity",
                    () -> new BlockEntityType<>(CoffeeMachineBlockEntity::new, Set.of(GrowableOresBlocks.COFFEE_MACHINE_Block.get())));

    public static final Supplier<BlockEntityType<CropFarmBlockEntity>> CROP_FARM_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("crop_farm_block_entity",
                    () -> new BlockEntityType<>(CropFarmBlockEntity::new, Set.of(GrowableOresBlocks.CROP_FARM_Block.get())));

    public static final Supplier<BlockEntityType<VendorMachineBlockEntity>> VENDOR_MACHINE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("vendor_machine_block_entity",
                    () -> new BlockEntityType<>(VendorMachineBlockEntity::new, Set.of(GrowableOresBlocks.VENDOR_MACHINE_Block.get())));

    public static void registerMachineEnergyEntity(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(EnergyStorage.SIDED, ALCHEMY_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, CABLE.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, COAL_GENERATOR_BE.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, NUCLEAR_REACTOR_BE.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, Macerator_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, Compressor_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, GENERATOR_WIND_MILL_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, GENERATOR_SOLAR_PANEL_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, MetalFormer_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, EnergyBox_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, ChargePad_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, MolecularTransformer_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, Extractor_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, Electric_Furnace_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, INDUCTION_FURNACE_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, Cutting_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, Recycler_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, Brew_Reactor_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, Ore_Washing_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, ELECTRIC_HEATER_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, SOLID_FUEL_HEATER_BE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, MATTER_GENERATOR_BE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, SACRED_GENERATOR_BE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, HEAT_CENTRIFUGE_BE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, PATTERN_STORAGE_BE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, REPLICATOR_BE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, FLUID_GENERATOR_BE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, CHUNK_LOADER_BE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, COFFEE_MACHINE_BLOCK_ENTITY_BLOCK_ENTITY_TYPE.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(EnergyStorage.SIDED, CROP_FARM_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.energyContainer.getSideStorage(direction));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, FLUID_TANK_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.fluidContainer);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, Brew_Reactor_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.fluidContainer);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, Ore_Washing_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.fluidContainer);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, BLAST_FURNACE_BLOCK_ENTITY_BLOCK_ENTITY_TYPE.get(), (blockEntity, direction) -> blockEntity.fluidContainer);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, MATTER_GENERATOR_BE.get(), (blockEntity, direction) -> blockEntity.fluidContainer);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, REPLICATOR_BE.get(), (blockEntity, direction) -> blockEntity.fluidContainer);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, FLUID_GENERATOR_BE.get(), (blockEntity, direction) -> blockEntity.fluidContainer);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, COFFEE_MACHINE_BLOCK_ENTITY_BLOCK_ENTITY_TYPE.get(), (blockEntity, direction) -> blockEntity.fluidContainer);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, PIPE_Stone_Fluid_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getFluidHandler());
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, PIPE_Wooden_Fluid_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getFluidHandler());
        event.registerBlockEntity(HeatStorage.SIDED, ELECTRIC_HEATER_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.heatContainer.getSideStorage(direction));
        event.registerBlockEntity(HeatStorage.SIDED, SOLID_FUEL_HEATER_BE.get(),(blockEntity, direction) -> blockEntity.heatContainer.getSideStorage(direction));
        event.registerBlockEntity(HeatStorage.SIDED, BLAST_FURNACE_BLOCK_ENTITY_BLOCK_ENTITY_TYPE.get(),(blockEntity, direction) -> blockEntity.heatContainer.getSideStorage(direction));
        event.registerBlockEntity(HeatStorage.SIDED, SACRED_GENERATOR_BE.get(),(blockEntity, direction) -> blockEntity.heatContainer.getSideStorage(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ALCHEMY_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, Macerator_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, Compressor_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, MetalFormer_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, MolecularTransformer_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, Extractor_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, Electric_Furnace_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, INDUCTION_FURNACE_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, Cutting_BLOCK_ENTITY.get(), (blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, Recycler_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, Brew_Reactor_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, Ore_Washing_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ELECTRIC_HEATER_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, SOLID_FUEL_HEATER_BE.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, MATTER_GENERATOR_BE.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, HEAT_CENTRIFUGE_BE.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, PATTERN_STORAGE_BE.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, REPLICATOR_BE.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, FLUID_GENERATOR_BE.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, CHUNK_LOADER_BE.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, COFFEE_MACHINE_BLOCK_ENTITY_BLOCK_ENTITY_TYPE.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
        event.registerBlockEntity(Capabilities.Item.BLOCK, CROP_FARM_BLOCK_ENTITY.get(),(blockEntity, direction) -> blockEntity.getItemHandler(direction));
    }

    public static void registerMapleBlockEntityType(BusGroup eventBus) {
        IndustrialElixir.LOGGER.debug("Registering MapleBlockEntityType for " + IndustrialElixir.MOD_ID);
        BLOCK_ENTITIES.register(eventBus);
    }
}
