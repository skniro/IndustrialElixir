package com.skniro.industrial_elixir.world.gamerules;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.serialization.Codec;
import com.skniro.industrial_elixir.IndustrialElixir;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.*;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.ToIntFunction;


public class MapleGameRules {
    public static final DeferredRegister<GameRule<?>> GAME_RULES = DeferredRegister.create(BuiltInRegistries.GAME_RULE.key(), IndustrialElixir.MOD_ID);

    public static RegistryObject<GameRule<Boolean>> HOT_SPRING_SOURCE_CONVERSION = registerBoolean("hot_spring_source_conversion", GameRuleCategory.UPDATES, true);

    private static RegistryObject<GameRule<Boolean>> registerBoolean(String id, GameRuleCategory category, boolean defaultValue) {
        return register(id, category, GameRuleType.BOOL, BooleanArgument.INSTANCE, Codec.BOOL, defaultValue, FeatureFlagSet.of(), GameRuleTypeVisitor::visitBoolean, (b) -> b ? 1 : 0);
    }

    private static <T> RegistryObject<GameRule<Boolean>> register(String id, GameRuleCategory category, GameRuleType typeHint, SerializableArgument.ContextFree<T> argumentType, Codec<T> codec, T defaultValue, FeatureFlagSet requiredFeatures, GameRules.VisitorCaller<T> visitorCaller, ToIntFunction<T> commandResultFunction) {
        return GAME_RULES.register(id, ()-> new GameRule(category, typeHint, argumentType, visitorCaller, codec, commandResultFunction, defaultValue, requiredFeatures));
    }

    public static void maplegamerule(BusGroup eventBus) {
        IndustrialElixir.LOGGER.debug("Registering IndustrialElixir Game Rules for " + IndustrialElixir.MOD_ID);
        GAME_RULES.register(eventBus);
    }
}
