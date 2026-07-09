package me.virb3.mcmouser.client.mixin;

import net.minecraft.Util;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ported from the original McMouser 1.21.9 jar (Yarn mappings) to Minecraft 26.2
 * (Mojang official mappings).
 *
 * Yarn -> Mojmap renames applied here:
 *   net.minecraft.client.Mouse                 -> net.minecraft.client.MouseHandler
 *   net.minecraft.util.Util                    -> net.minecraft.Util
 *   Util.getOperatingSystem()                  -> Util.getPlatform()
 *   Util.OperatingSystem.OSX                   -> Util.OS.OSX
 *
 * The two members below are annotated with the names that must exist in the
 * 26.2 Mojang mappings. See PORTING.md — if the build's mixin/refmap step can't
 * resolve them, these are the identifiers to double-check:
 *   - the target method  MouseHandler#simulateRightClick
 *   - the target field   InputQuirks.SIMULATE_RIGHT_CLICK_WITH_LONG_LEFT_CLICK
 */
@Mixin(MouseHandler.class)
public class MixinMouse {

    /** Horizontal scroll delta captured at the head of {@code onScroll}. */
    @Unique
    private double mcmouser$deltaX;

    /**
     * Disable the "a long left click simulates a right click" input quirk
     * (a touchscreen/trackpad behaviour) by making the guarding field read
     * always evaluate to {@code false}.
     */
    @Redirect(
        method = "simulateRightClick",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/input/InputQuirks;SIMULATE_RIGHT_CLICK_WITH_LONG_LEFT_CLICK:Z"
        )
    )
    private boolean mcmouser$disableLongPressRightClick() {
        return false;
    }

    /**
     * Remember the horizontal scroll amount for this scroll event so it can be
     * replayed as vertical scroll on macOS (see below).
     */
    @Inject(method = "onScroll", at = @At("HEAD"))
    private void mcmouser$captureHorizontalScroll(long windowHandle, double deltaX, double deltaY, CallbackInfo ci) {
        this.mcmouser$deltaX = deltaX;
    }

    /**
     * On macOS, a horizontal trackpad swipe arrives with {@code deltaY == 0} and
     * the movement in {@code deltaX}, so vanilla ignores it for hotbar scrolling.
     * When that happens, substitute the captured horizontal delta so the swipe
     * scrolls the hotbar like it does on other platforms.
     */
    @ModifyVariable(method = "onScroll", ordinal = 1, at = @At("LOAD"), argsOnly = true)
    private double mcmouser$horizontalScrollOnMac(double deltaY) {
        if (Util.getPlatform() == Util.OS.OSX && deltaY == 0.0) {
            return this.mcmouser$deltaX;
        }
        return deltaY;
    }
}
