package com.fee.feesneak.mixin;

import com.fee.feesneak.FeeSneak;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
    // Runs after the game reads the keyboard, and replaces only the sneak value
    @Inject(method = "tick", at = @At("TAIL"))
    private void feesneak$holdSneak(CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        // While riding, leave Shift as normal so you are not thrown off
        if (player == null || player.isPassenger()) return;
        Input keys = this.keyPresses;
        boolean inMenu = Minecraft.getInstance().screen != null;
        boolean sneak = FeeSneak.sneaking && (FeeSneak.menuSneak || !inMenu);
        this.keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(),
            keys.jump(), sneak, keys.sprint());
    }
}
