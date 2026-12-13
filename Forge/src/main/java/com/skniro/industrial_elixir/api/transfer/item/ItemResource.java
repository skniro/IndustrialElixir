package com.skniro.industrial_elixir.api.transfer.item;

import com.mojang.serialization.Codec;
import com.skniro.industrial_elixir.api.transfer.TransferPreconditions;
import com.skniro.industrial_elixir.api.transfer.resource.Resource;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Immutable item + components pair, without a count. */
public final class ItemResource implements Resource {
    public static final ItemResource EMPTY = new ItemResource(ItemStack.EMPTY);
    public static final Codec<ItemResource> CODEC = ItemStack.CODEC.xmap(ItemResource::of, r -> r.toStack(1));

    public static ItemResource of(ItemStack stack) {
        if (stack.isEmpty()) return EMPTY;
        return new ItemResource(stack.copyWithCount(1));
    }

    public static ItemResource of(ItemLike item) {
        if (item.asItem() == Items.AIR) return EMPTY;
        return new ItemResource(new ItemStack(item));
    }

    public static ItemResource of(ItemLike item, DataComponentPatch patch) {
        if (item.asItem() == Items.AIR) return EMPTY;
        return new ItemResource(new ItemStack(item.asItem().builtInRegistryHolder(), 1, patch));
    }

    private final ItemStack innerStack;

    private ItemResource(ItemStack stack) {
        this.innerStack = stack;
    }

    public Item value() {
        return innerStack.getItem();
    }

    public Item getItem() {
        return innerStack.getItem();
    }

    @Override
    public boolean isEmpty() {
        return innerStack.isEmpty();
    }

    public boolean matches(ItemStack stack) {
        return ItemStack.isSameItemSameComponents(stack, innerStack);
    }

    public boolean is(ItemLike item) {
        return innerStack.is(item.asItem());
    }

    public boolean test(Predicate<ItemStack> predicate) {
        return predicate.test(innerStack);
    }

    public boolean isComponentsPatchEmpty() {
        return innerStack.getComponentsPatch().isEmpty();
    }

    public DataComponentMap getComponents() {
        return innerStack.getComponents();
    }

    public DataComponentPatch getComponentsPatch() {
        return innerStack.getComponentsPatch();
    }

    @Nullable
    public <D> D get(DataComponentType<? extends D> type) {
        return innerStack.get(type);
    }

    public <D> ItemResource with(DataComponentType<D> type, @Nullable D data) {
        if (isEmpty()) return EMPTY;
        if (Objects.equals(get(type), data)) return this;
        ItemStack stack = innerStack.copy();
        stack.set(type, data);
        return of(stack);
    }

    public <D> ItemResource with(Supplier<? extends DataComponentType<D>> type, @Nullable D data) {
        return with(type.get(), data);
    }

    public ItemResource without(DataComponentType<?> type) {
        if (isEmpty()) return EMPTY;
        if (get(type) == null) return this;
        ItemStack stack = innerStack.copy();
        stack.remove(type);
        return of(stack);
    }

    public ItemStack toStack(int count) {
        TransferPreconditions.checkNonNegative(count);
        if (count == 0) return ItemStack.EMPTY;
        return innerStack.copyWithCount(count);
    }

    public ItemStack toStack() {
        return innerStack.copyWithCount(1);
    }

    public int getMaxStackSize() {
        return innerStack.getMaxStackSize();
    }

    public Component getHoverName() {
        return innerStack.getHoverName();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return ItemStack.isSameItemSameComponents(innerStack, ((ItemResource) obj).innerStack);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(innerStack);
    }

    @Override
    public String toString() {
        return String.valueOf(value()) + " [" + getComponentsPatch().size() + "]";
    }
}
