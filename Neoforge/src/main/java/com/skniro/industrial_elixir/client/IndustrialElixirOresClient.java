package com.skniro.industrial_elixir.client;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.api.data.model.BatteryLevelProperty;
import com.skniro.industrial_elixir.block.GeneralBlocks;
import com.skniro.industrial_elixir.block.GrowableOresBlocks;
import com.skniro.industrial_elixir.block.entity.AlchemyBlockEntityType;
import com.skniro.industrial_elixir.block.renderer.AlchemyblockentityRenderer;
import com.skniro.industrial_elixir.client.particle.MapleCampfireSmokeParticle;
import com.skniro.industrial_elixir.client.particle.MapleParticleTypes;
import com.skniro.industrial_elixir.compat.jei.IndustrialElixirJEIPlugin;
import com.skniro.industrial_elixir.compat.jei.IndustrialElixirJEIUtils;
import com.skniro.industrial_elixir.compat.rei.IndustrialModREIClient;
import com.skniro.industrial_elixir.compat.rei.IndustrialModREIUtils;
import com.skniro.industrial_elixir.fluid.IndustrialElixirFluids;
import com.skniro.industrial_elixir.fluid.init.BaseFluidType;
import com.skniro.industrial_elixir.screen.ingame.energybox.ChargePadBlockScreen;
import com.skniro.industrial_elixir.screen.ingame.energybox.EnergyBoxBlockScreen;
import com.skniro.industrial_elixir.screen.ingame.generator.heat.ElectricHeaterBlockScreen;
import com.skniro.industrial_elixir.screen.ingame.generator.heat.SolidFuelHeaterScreen;
import com.skniro.industrial_elixir.screen.ingame.machine.*;
import com.skniro.industrial_elixir.screen.ingame.machine.ChunkLoaderScreen;
import com.skniro.industrial_elixir.screen.ingame.machine.fluid.BrewReactorScreen;
import com.skniro.industrial_elixir.screen.ingame.machine.fluid.CoffeeMachineScreen;
import com.skniro.industrial_elixir.screen.ingame.machine.CropFarmBlockScreen;
import com.skniro.industrial_elixir.screen.ingame.machine.PatternStorageScreen;
import com.skniro.industrial_elixir.screen.ingame.machine.fluid.MatterGeneratorScreen;
import com.skniro.industrial_elixir.screen.ingame.machine.fluid.OreWashingScreen;
import com.skniro.industrial_elixir.screen.ingame.machine.fluid.ReplicatorScreen;
import com.skniro.industrial_elixir.screen.ingame.container.fluid.FluidTankScreen;
import com.skniro.industrial_elixir.screen.ingame.generator.CoalGeneratorScreen;
import com.skniro.industrial_elixir.screen.ingame.generator.fluid.FluidGeneratorScreen;
import com.skniro.industrial_elixir.screen.ingame.generator.GeneratorSolarPanelScreen;
import com.skniro.industrial_elixir.screen.ingame.generator.GeneratorWindMillScreen;
import com.skniro.industrial_elixir.screen.ingame.generator.NuclearReactorScreen;
import com.skniro.industrial_elixir.screen.ingame.generator.SacredGeneratorScreen;
import com.skniro.industrial_elixir.entity.MapleEntityType;
import com.skniro.industrial_elixir.screen.AlchemyScreenHandlerType;
import com.skniro.industrial_elixir.screen.AlchemyBlockScreenHandler;
import com.skniro.industrial_elixir.screen.ingame.machine.heat.ModBlastFurnaceScreen;
import com.skniro.industrial_elixir.screen.handler.machine.fluid.BrewReactorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.energybox.ChargePadScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.ChunkLoaderScreenHandler;
import com.skniro.industrial_elixir.screen.handler.generator.CoalGeneratorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.fluid.CoffeeMachineScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.CompressorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.CropFarmScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.CuttingScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.ElectricFurnaceScreenHandler;
import com.skniro.industrial_elixir.screen.handler.generator.heat.ElectricHeaterScreenHandler;
import com.skniro.industrial_elixir.screen.handler.energybox.EnergyBoxScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.ExtractorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.generator.fluid.FluidGeneratorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.container.fluid.FluidTankScreenHandler;
import com.skniro.industrial_elixir.screen.handler.generator.GeneratorSolarPanelScreenHandler;
import com.skniro.industrial_elixir.screen.handler.generator.GeneratorWindMillScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.HeatCentrifugeScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.InductionFurnaceScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.MaceratorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.fluid.MatterGeneratorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.MetalFormerScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.heat.ModBlastFurnaceScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.MolecularTransformerScreenHandler;
import com.skniro.industrial_elixir.screen.handler.generator.NuclearReactorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.fluid.OreWashingScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.PatternStorageScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.RecyclerScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.fluid.ReplicatorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.generator.SacredGeneratorScreenHandler;
import com.skniro.industrial_elixir.screen.handler.generator.heat.SolidFuelHeaterScreenHandler;
import com.skniro.industrial_elixir.screen.handler.machine.VendorMachineScreenHandler;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.MenuScreens;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Objects;

@EventBusSubscriber(modid = IndustrialElixir.MOD_ID, value = Dist.CLIENT)
public class IndustrialElixirOresClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {

        ChunkSectionLayer renderLayer2 = ChunkSectionLayer.CUTOUT;
        ModItemBlockRenderTypes.setRenderLayer(GeneralBlocks.Rubber_SAPLING.get(), renderLayer2);
        ModItemBlockRenderTypes.setRenderLayer(GeneralBlocks.Rubber_LEAVES.get(), renderLayer2);
        ModItemBlockRenderTypes.setRenderLayer(GrowableOresBlocks.GLASSFIBER_CABLE.get(), renderLayer2);
        ModItemBlockRenderTypes.setRenderLayer(GrowableOresBlocks.Pipe_Stone_Fluid_Block.get(), renderLayer2);
        ModItemBlockRenderTypes.setRenderLayer(GrowableOresBlocks.Pipe_Wooden_Fluid_Block.get(), renderLayer2);
        ModItemBlockRenderTypes.setRenderLayer(GeneralBlocks.Reinforced_Glass.get(), renderLayer2);

        ChunkSectionLayer renderLayer3 = ChunkSectionLayer.TRANSLUCENT;
        ModItemBlockRenderTypes.setRenderLayer(GrowableOresBlocks.FLUID_TANK_BLOCK.get(), renderLayer3);
        ModItemBlockRenderTypes.setRenderLayer(IndustrialElixirFluids.FLOWING_Hot_Spring.get(), renderLayer3);
        ModItemBlockRenderTypes.setRenderLayer(IndustrialElixirFluids.STILL_Hot_Spring.get(), renderLayer3);
        ModItemBlockRenderTypes.setRenderLayer(IndustrialElixirFluids.FLOWING_Fluid_AIR.get(), renderLayer3);
        ModItemBlockRenderTypes.setRenderLayer(IndustrialElixirFluids.STILL_Fluid_AIR.get(), renderLayer3);
        ModItemBlockRenderTypes.setRenderLayer(IndustrialElixirFluids.FLOWING_Fluid_UU.get(), renderLayer3);
        ModItemBlockRenderTypes.setRenderLayer(IndustrialElixirFluids.STILL_Fluid_UU.get(), renderLayer3);


    }

    @EventBusSubscriber(modid = IndustrialElixir.MOD_ID, value = Dist.CLIENT)
    public static class ClientGameEvents {
        @SubscribeEvent
        public static void onRecipesReceived(RecipesReceivedEvent event) {
            if(IndustrialElixirJEIUtils.isJEIAvailable()) {
                IndustrialElixirJEIPlugin.recipeMap = event.getRecipeMap();
            }

            if(IndustrialModREIUtils.isREIAvailable()) {
                IndustrialModREIClient.recipeMap = event.getRecipeMap();
            }
        }
    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        var rubber_boat = new ModelLayerLocation(Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "boat/rubber"), "main");
        var rubber_chest_boat = new ModelLayerLocation(Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "chest_boat/rubber"), "main");
        event.registerLayerDefinition(rubber_boat, BoatModel::createBoatModel);
        event.registerLayerDefinition(rubber_chest_boat, BoatModel::createChestBoatModel);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            registerMenuScreen(helper, AlchemyScreenHandlerType.ALCHEMY.get(), (menu, inventory, title) -> new AlchemyBlockScreen((AlchemyBlockScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.COAL_GENERATOR_SCREEN_HANDLER.get(), (menu, inventory, title) -> new CoalGeneratorScreen((CoalGeneratorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.NuclearReactor.get(), (menu, inventory, title) -> new NuclearReactorScreen((NuclearReactorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.SACRED_GENERATOR.get(), (menu, inventory, title) -> new SacredGeneratorScreen((SacredGeneratorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.Macerator.get(), (menu, inventory, title) -> new MaceratorBlockScreen((MaceratorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.Compressor.get(), (menu, inventory, title) -> new CompressorBlockScreen((CompressorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.GENERATOR_Wind_Mill_SCREEN_HANDLER.get(), (menu, inventory, title) -> new GeneratorWindMillScreen((GeneratorWindMillScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.GENERATOR_Solar_Panel_SCREEN_HANDLER.get(), (menu, inventory, title) -> new GeneratorSolarPanelScreen((GeneratorSolarPanelScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.MetalFormer.get(), (menu, inventory, title) -> new MetalFormerBlockScreen((MetalFormerScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.ChargePad.get(), (menu, inventory, title) -> new ChargePadBlockScreen((ChargePadScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.EnergyBox.get(), (menu, inventory, title) -> new EnergyBoxBlockScreen((EnergyBoxScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.MolecularTransformer.get(), (menu, inventory, title) -> new MolecularTransformerBlockScreen((MolecularTransformerScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.Extractor.get(), (menu, inventory, title) -> new ExtractorBlockScreen((ExtractorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.ElectricFurnace.get(), (menu, inventory, title) -> new ElectricFurnaceBlockScreen((ElectricFurnaceScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.InductionFurnace.get(), (menu, inventory, title) -> new InductionFurnaceBlockScreen((InductionFurnaceScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.Cutting.get(), (menu, inventory, title) -> new CuttingBlockScreen((CuttingScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.Recycler.get(), (menu, inventory, title) -> new RecyclerBlockScreen((RecyclerScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.BrewReactor.get(), (menu, inventory, title) -> new BrewReactorScreen((BrewReactorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.OreWashing.get(), (menu, inventory, title) -> new OreWashingScreen((OreWashingScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.FluidTank.get(), (menu, inventory, title) -> new FluidTankScreen((FluidTankScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.ElectricHeater.get(), (menu, inventory, title) -> new ElectricHeaterBlockScreen((ElectricHeaterScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.SolidFuelHeater.get(), (menu, inventory, title) -> new SolidFuelHeaterScreen((SolidFuelHeaterScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.ModBlastFurnace.get(), (menu, inventory, title) -> new ModBlastFurnaceScreen((ModBlastFurnaceScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.HeatCentrifuge.get(), (menu, inventory, title) -> new HeatCentrifugeBlockScreen((HeatCentrifugeScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.MatterGenerator.get(), (menu, inventory, title) -> new MatterGeneratorScreen((MatterGeneratorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.PatternStorage.get(), (menu, inventory, title) -> new PatternStorageScreen((PatternStorageScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.Replicator.get(), (menu, inventory, title) -> new ReplicatorScreen((ReplicatorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.FluidGenerator.get(), (menu, inventory, title) -> new FluidGeneratorScreen((FluidGeneratorScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.ChunkLoader.get(), (menu, inventory, title) -> new ChunkLoaderScreen((ChunkLoaderScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.CoffeeMachine.get(), (menu, inventory, title) -> new CoffeeMachineScreen((CoffeeMachineScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.CropFarm.get(), (menu, inventory, title) -> new CropFarmBlockScreen((CropFarmScreenHandler) menu, inventory, title));
            registerMenuScreen(helper, AlchemyScreenHandlerType.VendorMachine.get(), (menu, inventory, title) -> new VendorMachineScreen((VendorMachineScreenHandler) menu, inventory, title));
        });
    }

    private static void registerMenuScreen(RegisterEvent.RegisterHelper<MenuScreens.ScreenConstructor<?, ?>> helper, MenuType<?> type, MenuScreens.ScreenConstructor constructor) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type)), constructor);
    }

    @SubscribeEvent
    public static void registerClientRenderers(RegisterEvent event) {
        var rubberBoat = new ModelLayerLocation(Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "boat/rubber"), "main");
        var rubberChestBoat = new ModelLayerLocation(Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "chest_boat/rubber"), "main");
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            registerEntity(helper, (EntityType) MapleEntityType.RUBBER_BOAT.get(), (EntityRendererProvider) context -> new BoatRenderer(context, rubberBoat));
            registerEntity(helper, (EntityType) MapleEntityType.RUBBER_CHEST_BOAT.get(), (EntityRendererProvider) context -> new BoatRenderer(context, rubberChestBoat));
        });
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper ->
                registerBlockEntity(helper, AlchemyBlockEntityType.ALCHEMY_BLOCK_ENTITY.get(), AlchemyblockentityRenderer::new));
        event.register(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, helper ->
                helper.register(BatteryLevelProperty.ID, BatteryLevelProperty.TYPE));
    }

    private static <T extends Entity> void registerEntity(RegisterEvent.RegisterHelper<EntityRendererProvider<?>> helper, EntityType<T> type, EntityRendererProvider<T> provider) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(type)), provider);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntity(RegisterEvent.RegisterHelper<BlockEntityRendererProvider<?, ?>> helper, BlockEntityType<T> type, BlockEntityRendererProvider<T, S> provider) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
    }

    @SubscribeEvent
    public static void onRegisterFluidModels(RegisterFluidModelsEvent event) {
        event.register(IndustrialElixirFluids.STILL_Fluid_UU.get(), BaseFluidType.Fluid_UU_MODEL);
        event.register(IndustrialElixirFluids.STILL_Fluid_AIR.get(), BaseFluidType.Fluid_AIR_MODEL);
        event.register(IndustrialElixirFluids.STILL_Hot_Spring.get(), BaseFluidType.Fluid_HOT_SPRING_MODEL);
    }

    @SubscribeEvent
    public static void onParticleFactoryRegistration(RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
            registerSpriteSet(helper, MapleParticleTypes.HOT_SPRING.get(), MapleCampfireSmokeParticle.CosySmokeFactory::new);
        });
    }

    private static <T extends ParticleOptions> void registerSpriteSet(RegisterEvent.RegisterHelper<ParticleProvider<?>> helper, ParticleType<T> type, ParticleResources.SpriteParticleRegistration<T> registration) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.PARTICLE_TYPE.getKey(type)), ParticleResources.instantiateSpriteParticleRegistration(type, registration));
    }
}
