package jockeyphilosopher.extended_sounds.mixin;

import jockeyphilosopher.extended_sounds.Config;
import jockeyphilosopher.extended_sounds.FurnaceSoundLimiter;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Random;

@Mixin(LiquidBlock.class)
public abstract class LiquidBlockSoundMixin {

    @Unique
    private static final int MAX_LAVA_AMBIENT = 4;
    @Unique
    private static final long LAVA_AMBIENT_WINDOW_MS = 3000L;
    @Unique
    private static final int MAX_LAVA_POP = 6;
    @Unique
    private static final long LAVA_POP_WINDOW_MS = 1500L;
    @Unique
    private static final double LAVA_MAX_DISTANCE = 16.0D;

    @Unique
    private static final ArrayDeque<Long> extended_sounds$recentAmbient = new ArrayDeque<>();
    @Unique
    private static final ArrayDeque<Long> extended_sounds$recentPop = new ArrayDeque<>();

    @Unique
    private static boolean extended_sounds$tryAcquire(ArrayDeque<Long> queue, int max, long windowMs) {
        long now = System.currentTimeMillis();
        while (!queue.isEmpty() && now - queue.peekFirst() > windowMs) {
            queue.pollFirst();
        }
        if (queue.size() >= max) {
            return false;
        }
        queue.addLast(now);
        return true;
    }

    @Inject(
            method = "randomDisplayTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;addParticle(Ljava/lang/String;DDDDDD)V")
    )
    private void extended_sounds$lavaPop(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!Config.config.environment.enableLavaSounds) return;

        LiquidBlock self = (LiquidBlock) (Object) this;
        if (self.material != Material.LAVA) return;
        if (!FurnaceSoundLimiter.isWithinDistance(x + 0.5D, y + 1.0D, z + 0.5D, LAVA_MAX_DISTANCE)) return;
        if (!extended_sounds$tryAcquire(extended_sounds$recentPop, MAX_LAVA_POP, LAVA_POP_WINDOW_MS)) return;

        world.playSound((double) x + random.nextFloat(), (double) y + 1.0D, (double) z + random.nextFloat(),
                "extended_sounds:lava_pop",
                0.2F + random.nextFloat() * 0.2F,
                0.9F + random.nextFloat() * 0.15F);
    }

    @Inject(method = "randomDisplayTick", at = @At("TAIL"))
    private void extended_sounds$lavaAmbient(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!Config.config.environment.enableLavaSounds) return;

        LiquidBlock self = (LiquidBlock) (Object) this;
        if (self.material != Material.LAVA) return;
        if (world.getMaterial(x, y + 1, z) != Material.AIR) return;
        if (random.nextInt(200) != 0) return;
        if (!FurnaceSoundLimiter.isWithinDistance(x + 0.5D, y + 0.5D, z + 0.5D, LAVA_MAX_DISTANCE)) return;
        if (!extended_sounds$tryAcquire(extended_sounds$recentAmbient, MAX_LAVA_AMBIENT, LAVA_AMBIENT_WINDOW_MS)) return;

        world.playSound((double) x + 0.5D, (double) y + 0.5D, (double) z + 0.5D,
                "extended_sounds:lava",
                0.2F + random.nextFloat() * 0.2F,
                0.9F + random.nextFloat() * 0.15F);
    }
}