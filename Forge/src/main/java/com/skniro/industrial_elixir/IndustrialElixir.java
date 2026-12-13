package com.skniro.industrial_elixir;

import com.skniro.industrial_elixir.api.capabilities.ForgeCapabilityBridge;
import com.skniro.industrial_elixir.api.capabilities.RegisterCapabilitiesEvent;
import com.skniro.industrial_elixir.api.item.replicator.ReplicatorValueMap;
import com.skniro.industrial_elixir.block.entity.AlchemyBlockEntityType;
import com.skniro.industrial_elixir.block.entity.cable.CableElectrocutionEvent;
import com.skniro.industrial_elixir.energy.heat.impl.HeatImpl;
import com.skniro.industrial_elixir.energy.impl.EnergyImpl;
import com.skniro.industrial_elixir.item.init.QuantumSuitItem;
import com.skniro.industrial_elixir.networking.ModMessages;
import com.skniro.industrial_elixir.util.ModFuel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandles;

@Mod(IndustrialElixir.MOD_ID)
public class IndustrialElixir {
    public static final String MOD_ID = "industrial_elixir";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public IndustrialElixir(FMLJavaModLoadingContext context) {
        BusGroup modBusGroup = context.getModBusGroup();

        ModContent.registerCommand(modBusGroup);
        ModContent.registerItem(modBusGroup);
        ModContent.registerFluids(modBusGroup);
        ModContent.registerBlock(modBusGroup);
        ModContent.registerEntity(modBusGroup);
        ModContent.CreativeTab(modBusGroup);
        ModContent.WorldGen(modBusGroup);
        ModContent.registerOthers(modBusGroup);

        EnergyImpl.register(modBusGroup);
        HeatImpl.register(modBusGroup);
        ModMessages.register();

        FMLCommonSetupEvent.getBus(modBusGroup).addListener(event -> event.enqueueWork(() -> {
            ReplicatorValueMap.registerDefaults();
            ModFuel.registerFuel();

            RegisterCapabilitiesEvent capEvent = new RegisterCapabilitiesEvent();
            EnergyImpl.init(capEvent);
            HeatImpl.init(capEvent);
            ModContent.FluidCellinit(capEvent);
            AlchemyBlockEntityType.registerMachineEnergyEntity(capEvent);
            ForgeCapabilityBridge.init();
        }));

        BusGroup.DEFAULT.register(MethodHandles.lookup(), this);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    @SubscribeEvent
    public boolean onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return false;
        }
        DamageSource source = event.getSource();

        // Fall damage negation (Quantum Boots)
        if (source.typeHolder().is(DamageTypeTags.IS_FALL)) {
            return QuantumSuitItem.tryNegateFallDamage(player);
        }

        // Lava immunity (full Quantum set)
        if (source.typeHolder().is(DamageTypeTags.IS_FIRE)
                && player.isInLava()
                && QuantumSuitItem.hasFullQuantumSet(player)) {
            return true;
        }
        float amount = event.getAmount();
        // General damage absorption for all quantum pieces
        if (amount > 0) {
            return !QuantumSuitItem.absorbDamage(player, amount, source);
        }

        return false;
    }

    @SubscribeEvent
    public void onElectrocution(CableElectrocutionEvent event) {
        LivingEntity entity = event.getLivingEntity();

        ModContent.Cables cable = event.getCableType();
    }
}
