package jockeyphilosopher.extended_sounds.mixin;

import jockeyphilosopher.extended_sounds.Config;
import jockeyphilosopher.extended_sounds.ExtendedSoundsLoop;
import jockeyphilosopher.extended_sounds.FurnaceSoundLimiter;
import net.minecraft.block.RailBlock;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecartEntity.class)
public abstract class MinecartEntitySoundMixin {

    @Unique
    private static final double MINECART_MAX_DISTANCE = 20.0D;

    @Unique
    private boolean extended_sounds$wasMoving = false;

    @Inject(method = "tick", at = @At("TAIL"))
    private void extended_sounds$rollSound(CallbackInfo ci) {
        MinecartEntity self = (MinecartEntity) (Object) this;
        if (self.world == null) return;

        boolean moving = Config.config.entity.enableMinecartRolling
                && (!(self.passenger instanceof PlayerEntity) || self.passenger instanceof ClientPlayerEntity)
                && (self.velocityX * self.velocityX + self.velocityZ * self.velocityZ) > 0.0015
                && FurnaceSoundLimiter.isWithinDistance(self.x, self.y, self.z, MINECART_MAX_DISTANCE);

        if (moving) {
            int ix = MathHelper.floor(self.x);
            int iy = MathHelper.floor(self.y);
            int iz = MathHelper.floor(self.z);
            if (RailBlock.isRail(self.world, ix, iy - 1, iz)) {
                iy--;
            }
            moving = RailBlock.isRail(self.world, ix, iy, iz);
        }

        if (moving) {
            if (!extended_sounds$wasMoving) {
                ExtendedSoundsLoop.startMinecart(self.id, (float) self.x, (float) self.y, (float) self.z);
            } else {
                ExtendedSoundsLoop.updateMinecartPosition(self.id, (float) self.x, (float) self.y, (float) self.z);
            }
        } else if (extended_sounds$wasMoving) {
            ExtendedSoundsLoop.stopMinecart(self.id);
        }

        extended_sounds$wasMoving = moving;
    }

    @Inject(method = "markDead", at = @At("HEAD"))
    private void extended_sounds$stopSoundOnDestroy(CallbackInfo ci) {
        MinecartEntity self = (MinecartEntity) (Object) this;
        if (extended_sounds$wasMoving) {
            ExtendedSoundsLoop.stopMinecart(self.id);
            extended_sounds$wasMoving = false;
        }
    }
}