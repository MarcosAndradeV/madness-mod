package com.madness.mixin;

import com.madness.effect.InsanityHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.HoneyBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HoneyBottleItem.class)
public class HoneyBottleItemMixin {

    @Inject(method = "finishUsing", at = @At("HEAD"))
    private void madness$clearInsanityOnHoney(
        ItemStack stack,
        World world,
        LivingEntity user,
        CallbackInfoReturnable<ItemStack> cir
    ) {
        if (!world.isClient) {
            InsanityHelper.clearInsanity(user);
        }
    }
}
