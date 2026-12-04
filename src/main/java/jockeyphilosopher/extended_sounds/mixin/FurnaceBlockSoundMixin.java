package jockeyphilosopher.extended_sounds.mixin;

import jockeyphilosopher.extended_sounds.Config;
import jockeyphilosopher.extended_sounds.FurnaceSoundLimiter;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(FurnaceBlock.class)
public abstract class FurnaceBlockSoundMixin {

    @Inject(
            method = "randomDisplayTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockMeta(III)I")
    )
    private void extended_sounds$crackleSound(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!Config.config.environment.enableFurnaceCrackle) return;
        if (random.nextInt(20) != 0) return;

        double fx = (double) x + 0.5D;
        double fy = (double) y + 0.5D;
        double fz = (double) z + 0.5D;

        if (!FurnaceSoundLimiter.isAudible(fx, fy, fz)) return;
        if (!FurnaceSoundLimiter.tryAcquire()) return;

        float pitch = 0.8F + random.nextFloat() * 0.2F;
        world.playSound(fx, fy, fz, "extended_sounds:furnace_fire_crackle", 1.0F, pitch);
    }
}