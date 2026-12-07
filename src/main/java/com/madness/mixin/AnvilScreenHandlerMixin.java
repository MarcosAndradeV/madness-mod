package com.madness.mixin;

import com.madness.Madness;
import com.madness.component.ModComponents;
import com.madness.item.ModItems;
import com.madness.item.custom.MadnessMaulItem;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin extends ForgingScreenHandler {

    @Shadow
    private int repairItemUsage;

    @Shadow
    private String newItemName;

    @Shadow
    @Final
    private Property levelCost;

    protected AnvilScreenHandlerMixin(
        @Nullable ScreenHandlerType<?> type,
        int syncId,
        PlayerInventory playerInventory,
        ScreenHandlerContext context
    ) {
        super(type, syncId, playerInventory, context);
    }

    @Inject(method = "updateResult", at = @At("HEAD"), cancellable = true)
    private void madness$imbueMadnessMaul(CallbackInfo ci) {
        ItemStack left = this.input.getStack(0);
        ItemStack right = this.input.getStack(1);
        if (!(left.getItem() instanceof MadnessMaulItem) || !right.isOf(ModItems.MAD_CORE)) {
            return;
        }

        int currentLevel = MadnessMaulItem.getGildedEdgeLevel(left);
        if (currentLevel >= 3) {
            this.output.setStack(0, ItemStack.EMPTY);
            this.levelCost.set(0);
            ci.cancel();
            return;
        }

        ItemStack out = left.copy();
        int nextLevel = currentLevel + 1;
        out.set(ModComponents.GILDED_EDGE, nextLevel);

        int cost = 5 * nextLevel;
        if (this.newItemName != null && !this.newItemName.isBlank()
            && !this.newItemName.equals(left.getName().getString())) {
            out.set(DataComponentTypes.CUSTOM_NAME, Text.literal(this.newItemName));
            cost += 1;
        }

        this.repairItemUsage = 1;
        this.levelCost.set(cost);
        this.output.setStack(0, out);
        this.sendContentUpdates();
        ci.cancel();
    }

    @Inject(method = "onTakeOutput", at = @At("HEAD"))
    private void madness$grantGildedEdgeAdvancement(
        PlayerEntity player,
        ItemStack stack,
        CallbackInfo ci
    ) {
        if (player instanceof ServerPlayerEntity serverPlayer
            && stack.getItem() instanceof MadnessMaulItem
            && MadnessMaulItem.getGildedEdgeLevel(stack) > 0) {
            AdvancementEntry entry = serverPlayer.server
                .getAdvancementLoader()
                .get(Identifier.of(Madness.MOD_ID, "gilded_edge"));
            if (entry != null) {
                serverPlayer.getAdvancementTracker().grantCriterion(entry, "imbued");
            }
        }
    }
}
