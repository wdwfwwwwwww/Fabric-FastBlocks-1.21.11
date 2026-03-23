package net.nlpixel.fastblocks.mixin;

import net.minecraft.client.MinecraftClient;
import net.nlpixel.fastblocks.FastBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class FastPlaceMixin {
    @Shadow private int itemUseCooldown;

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        if (FastBlocks.isEnabled) {
            if (this.itemUseCooldown > FastBlocks.placeDelay) {
                this.itemUseCooldown = FastBlocks.placeDelay;
            }
        }
    }
}