package com.skniro.industrial_elixir.api.capabilities;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A capability that can be queried from an item stack. */
public final class ItemCapability<T, C> {
    public static <T, C> ItemCapability<T, C> create(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        return new ItemCapability<>(name, typeClass, contextClass);
    }

    private final Identifier name;
    private final Class<T> typeClass;
    private final Class<C> contextClass;
    private final Map<Item, List<ICapabilityProvider<ItemStack, C, T>>> providers = new HashMap<>();
    @Nullable
    private ForeignProvider<T, C> foreignProvider;

    private ItemCapability(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        this.name = name;
        this.typeClass = typeClass;
        this.contextClass = contextClass;
    }

    public Identifier name() {
        return name;
    }

    public Class<T> typeClass() {
        return typeClass;
    }

    public Class<C> contextClass() {
        return contextClass;
    }

    /** Bridge for stacks that have no own provider (items of other mods). */
    public void setForeignProvider(@Nullable ForeignProvider<T, C> provider) {
        this.foreignProvider = provider;
    }

    void register(Item item, ICapabilityProvider<ItemStack, C, T> provider) {
        providers.computeIfAbsent(item, i -> new ArrayList<>()).add(provider);
    }

    @Nullable
    public T getCapability(ItemStack stack, C context) {
        if (stack.isEmpty()) return null;
        List<ICapabilityProvider<ItemStack, C, T>> list = providers.get(stack.getItem());
        if (list != null) {
            for (ICapabilityProvider<ItemStack, C, T> provider : list) {
                T result = provider.getCapability(stack, context);
                if (result != null) return result;
            }
        }
        if (foreignProvider != null) {
            return foreignProvider.get(stack, context);
        }
        return null;
    }

    @FunctionalInterface
    public interface ForeignProvider<T, C> {
        @Nullable
        T get(ItemStack stack, C context);
    }

    @Override
    public String toString() {
        return "ItemCapability[" + name + "]";
    }
}
