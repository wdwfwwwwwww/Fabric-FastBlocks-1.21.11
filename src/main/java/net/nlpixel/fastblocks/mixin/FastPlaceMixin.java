package net.nlpixel.fastblocks.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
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
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (!FastBlocks.isEnabled || client.player == null) return;

        if ((isPicked(client.player.getMainHandStack()) || isPicked(client.player.getOffHandStack()))
                && this.itemUseCooldown > FastBlocks.placeDelay) {
            this.itemUseCooldown = FastBlocks.placeDelay;
        }
    }

    private static boolean isPicked(ItemStack stack) {
        return !stack.isEmpty()
                && FastBlocks.fastItems.contains(Registries.ITEM.getId(stack.getItem()).toString());
    }
}
