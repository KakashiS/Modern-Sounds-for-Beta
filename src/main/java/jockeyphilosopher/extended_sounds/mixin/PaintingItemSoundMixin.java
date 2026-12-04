package jockeyphilosopher.extended_sounds.mixin;

import jockeyphilosopher.extended_sounds.Config;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PaintingItem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PaintingItem.class)
public abstract class PaintingItemSoundMixin {

    @Unique
    private final int[] extended_sounds$countStack = new int[8];

    @Unique
    private int extended_sounds$stackDepth = 0;

    @Inject(method = "useOnBlock", at = @At("HEAD"))
    private void extended_sounds$rememberCount(ItemStack stack, PlayerEntity user, World world,
                                               int x, int y, int z, int side,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (extended_sounds$stackDepth < extended_sounds$countStack.length) {
            extended_sounds$countStack[extended_sounds$stackDepth] = stack != null ? stack.count : 0;
        }
        extended_sounds$stackDepth++;
    }

    @Inject(method = "useOnBlock", at = @At("RETURN"))
    private void extended_sounds$placeSound(ItemStack stack, PlayerEntity user, World world,
                                            int x, int y, int z, int side,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (extended_sounds$stackDepth <= 0) {
            extended_sounds$stackDepth = 0;
            return;
        }
        extended_sounds$stackDepth--;
        if (extended_sounds$stackDepth >= extended_sounds$countStack.length) return;

        int countBefore = extended_sounds$countStack[extended_sounds$stackDepth];
        if (!Config.config.items.enablePaintingSounds || stack == null) return;

        if (stack.count < countBefore) {
            world.playSound(
                    (double) x + 0.5D,
                    (double) y + 0.5D,
                    (double) z + 0.5D,
                    "extended_sounds:painting_place",
                    0.7F,
                    1.0F
            );
        }
    }
}