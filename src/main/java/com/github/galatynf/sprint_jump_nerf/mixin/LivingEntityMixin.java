package com.github.galatynf.sprint_jump_nerf.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    @Unique
    private int ticksSinceLastJump = 0;

    public LivingEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @ModifyExpressionValue(method = "jump", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isSprinting()Z"))
    private boolean removeBoost(boolean original) {
        if(this.isSprinting() && ticksSinceLastJump >= 60) {
            ticksSinceLastJump = 0;
            return true;
        }
        return false;
    }

    @Inject(method = "tick", at=@At("HEAD"))
    private void incrementTickJump(CallbackInfo ci) {

        ticksSinceLastJump += ticksSinceLastJump < 60 ? 1 : 0;
    }
}
