package jockeyphilosopher.extended_sounds.mixin;

import jockeyphilosopher.extended_sounds.Config;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BucketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BucketItem.class)
public abstract class BucketItemSoundMixin {

    @Shadow
    private int fluidBlockId;

    @Unique
    private int extended_sounds$action = 0;
    @Unique
    private int extended_sounds$x;
    @Unique
    private int extended_sounds$y;
    @Unique
    private int extended_sounds$z;
    @Unique
    private int extended_sounds$priorId;

    @Inject(method = "use", at = @At("HEAD"))
    private void extended_sounds$resetAction(ItemStack stack, World world, PlayerEntity user,
                                             CallbackInfoReturnable<ItemStack> cir) {
        extended_sounds$action = 0;
    }

    @Redirect(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;raycast(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Z)Lnet/minecraft/util/hit/HitResult;"
            )
    )
    private HitResult extended_sounds$captureRaycast(World world, Vec3d start, Vec3d end, boolean fluids) {
        HitResult hit = world.raycast(start, end, fluids);
        if (!Config.config.items.enableBucketSounds || this.fluidBlockId < 0) {
            return hit;
        }
        if (hit == null || hit.type != HitResultType.BLOCK) {
            return hit;
        }

        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;

        if (this.fluidBlockId == 0) {
            if (world.getBlockMeta(x, y, z) != 0) return hit;
            Material material = world.getMaterial(x, y, z);
            if (material == Material.WATER) {
                extended_sounds$action = 1;
            } else if (material == Material.LAVA) {
                extended_sounds$action = 2;
            } else {
                return hit;
            }
        } else {
            int side = hit.side;
            if (side == 0) --y;
            if (side == 1) ++y;
            if (side == 2) --z;
            if (side == 3) ++z;
            if (side == 4) --x;
            if (side == 5) ++x;

            if (!(world.isAir(x, y, z) || !world.getMaterial(x, y, z).isSolid())) return hit;

            Block fluidBlock = (this.fluidBlockId < Block.BLOCKS.length) ? Block.BLOCKS[this.fluidBlockId] : null;
            Material fluidMaterial = fluidBlock != null ? fluidBlock.material : null;
            boolean water = fluidMaterial == Material.WATER;
            boolean lava = fluidMaterial == Material.LAVA;

            if (water && world.dimension.evaporatesWater) return hit;
            if (water) {
                extended_sounds$action = 3;
            } else if (lava) {
                extended_sounds$action = 4;
            } else {
                return hit;
            }
            extended_sounds$priorId = world.getBlockId(x, y, z);
        }

        extended_sounds$x = x;
        extended_sounds$y = y;
        extended_sounds$z = z;
        return hit;
    }

    @Inject(method = "use", at = @At("RETURN"))
    private void extended_sounds$afterUse(ItemStack stack, World world, PlayerEntity user,
                                          CallbackInfoReturnable<ItemStack> cir) {
        int action = extended_sounds$action;
        extended_sounds$action = 0;
        if (action == 0 || user == null) return;

        int now = world.getBlockId(extended_sounds$x, extended_sounds$y, extended_sounds$z);
        boolean bucketUsed = cir.getReturnValue() != stack;
        String sound = null;

        switch (action) {
            case 1:
                if (world.isAir(extended_sounds$x, extended_sounds$y, extended_sounds$z)) {
                    sound = "extended_sounds:fill_water_bucket";
                }
                break;
            case 2:
                if (world.isAir(extended_sounds$x, extended_sounds$y, extended_sounds$z)) {
                    sound = "extended_sounds:fill_lava_bucket";
                }
                break;
            case 3:
                if (world.getMaterial(extended_sounds$x, extended_sounds$y, extended_sounds$z) == Material.WATER
                        && (now != extended_sounds$priorId || bucketUsed)) {
                    sound = "extended_sounds:empty_water_bucket";
                }
                break;
            case 4:
                if (world.getMaterial(extended_sounds$x, extended_sounds$y, extended_sounds$z) == Material.LAVA
                        && (now != extended_sounds$priorId || bucketUsed)) {
                    sound = "extended_sounds:empty_lava_bucket";
                }
                break;
            default:
                break;
        }

        if (sound != null) {
            world.playSound(user, sound, 1.0F, 1.0F);
        }
    }
}