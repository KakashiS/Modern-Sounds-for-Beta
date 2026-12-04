package jockeyphilosopher.extended_sounds.mixin;

import jockeyphilosopher.extended_sounds.Config;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FoodItem.class)
public abstract class FoodItemSoundMixin {

    @Unique
    private final int[] extended_sounds$countStack = new int[8];

    @Unique
    private int extended_sounds$stackDepth = 0;

    @Inject(method = "use", at = @At("HEAD"))
    private void extended_sounds$rememberCount(ItemStack stack, World world, PlayerEntity user,
                                               CallbackInfoReturnable<ItemStack> cir) {
        if (extended_sounds$stackDepth < extended_sounds$countStack.length) {
            extended_sounds$countStack[extended_sounds$stackDepth] = stack != null ? stack.count : 0;
        }
        extended_sounds$stackDepth++;
    }

    @Inject(method = "use", at = @At("RETURN"))
    private void extended_sounds$eatSound(ItemStack stack, World world, PlayerEntity user,
                                          CallbackInfoReturnable<ItemStack> cir) {
        if (extended_sounds$stackDepth <= 0) {
            extended_sounds$stackDepth = 0;
            return;
        }
        extended_sounds$stackDepth--;
        if (extended_sounds$stackDepth >= extended_sounds$countStack.length) return;

        int countBefore = extended_sounds$countStack[extended_sounds$stackDepth];
        if (!Config.config.items.enableEatSound || user == null || stack == null) return;
        if (stack.count >= countBefore) return;

        world.playSound(user, "extended_sounds:eat", 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
    }
}