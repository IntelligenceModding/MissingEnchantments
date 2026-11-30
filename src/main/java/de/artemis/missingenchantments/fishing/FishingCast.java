package de.artemis.missingenchantments.fishing;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public interface FishingCast {
    void missingenchantments$rememberCast(InteractionHand hand, ItemStack rod);
}
