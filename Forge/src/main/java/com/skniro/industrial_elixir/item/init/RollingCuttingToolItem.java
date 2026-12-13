package com.skniro.industrial_elixir.item.init;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

public class RollingCuttingToolItem extends Item {

    public RollingCuttingToolItem(Properties settings) {
        super(settings.durability(80));
    }

    @Override
    public ItemStackTemplate getCraftingRemainder(ItemStack itemStack) {
        var copy = itemStack.copyWithCount(1);
        int damage = copy.getDamageValue() + 1;

        if (damage >= copy.getMaxDamage()) {
            return ItemStack.EMPTY.getCraftingRemainder();
        }
        copy.setDamageValue(damage);
        return ItemStackTemplate.fromNonEmptyStack(copy);
    }
}