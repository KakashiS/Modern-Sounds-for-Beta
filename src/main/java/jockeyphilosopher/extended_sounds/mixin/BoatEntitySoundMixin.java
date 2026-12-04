package jockeyphilosopher.extended_sounds.mixin;

import jockeyphilosopher.extended_sounds.Config;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BoatEntity.class)
public abstract class BoatEntitySoundMixin {

    @Unique
    private int extended_sounds$waterTimer = 16;

    @Inject(method = "tick", at = @At("TAIL"))
    private void extended_sounds$waterSound(CallbackInfo ci) {
        if (!Config.config.entity.enableBoatWater) {
            extended_sounds$waterTimer = 0;
            return;
        }

        BoatEntity self = (BoatEntity) (Object) this;
        if (self.world == null) return;

        boolean moving = (!(self.passenger instanceof PlayerEntity) || self.passenger instanceof ClientPlayerEntity)
                && (self.velocityX * self.velocityX + self.velocityZ * self.velocityZ) > 0.0015
                && extended_sounds$isOnWater(self);

        if (moving) {
            extended_sounds$waterTimer--;
            if (extended_sounds$waterTimer <= 0) {
                extended_sounds$waterTimer = 13 + self.world.random.nextInt(3);
                float pitch = 0.95F + self.world.random.nextFloat() * 0.1F;
                self.world.playSound(self, "extended_sounds:boat_water", 0.5F, pitch);
            }
        } else {
            extended_sounds$waterTimer = 0;
        }
    }

    @Unique
    private boolean extended_sounds$isOnWater(BoatEntity boat) {
        int x = MathHelper.floor(boat.x);
        int y = MathHelper.floor(boat.boundingBox.minY);
        int z = MathHelper.floor(boat.z);

        return boat.world.getMaterial(x, y, z) == Material.WATER
                || boat.world.getMaterial(x, y - 1, z) == Material.WATER;
    }
}