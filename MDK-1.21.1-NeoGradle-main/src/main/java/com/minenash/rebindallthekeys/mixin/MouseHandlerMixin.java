package com.minenash.rebindallthekeys.mixin;

import com.minenash.rebindallthekeys.KeyBindings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin into {@link MouseHandler} to redirect scroll wheel events through our
 * keybind system, and to inject synthetic scrolls when the SCROLL_UP /
 * SCROLL_DOWN keys are pressed.
 *
 * <h3>Two things happen here:</h3>
 * <ol>
 *   <li><b>Scroll-key simulation</b> — The tick handler
 *       ({@link com.minenash.rebindallthekeys.client.ClientTickHandler}) detects
 *       SCROLL_UP / SCROLL_DOWN presses each tick and sets static flags.  We read
 *       those flags inside the scroll callback and, when set, fire a synthetic
 *       scroll delta identical to a real scroll event.</li>
 *   <li><b>Screen scroll</b> — When a screen is open and the SCROLL_UP / SCROLL_DOWN
 *       key is held, we pass the synthetic scroll to the screen's
 *       {@code mouseScrolled()} handler.</li>
 * </ol>
 *
 * <p>We inject at {@code HEAD} with a cancellable {@link CallbackInfo} so we can
 * prevent the real scroll from reaching vanilla when we want to reroute it.
 *
 * <p><b>Fabric parity:</b><br>
 * In Fabric (Yarn) this class is {@code MouseHandler} (same name) and the method
 * is {@code onMouseScroll()} / {@code method_1602()}.  The logic is identical.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Shadow @Final
    private Minecraft minecraft;

    // Static flags set by ClientTickHandler each tick for the scroll-key feature.
    // We use dedicated fields here rather than importing ClientTickHandler to
    // avoid circular dependencies in the mixin loading phase.
    public static volatile int pendingScrollUp   = 0;
    public static volatile int pendingScrollDown = 0;

    /**
     * Injected at the HEAD of {@code onScroll()}.
     *
     * <p>Steps:
     * <ol>
     *   <li>Check if SCROLL_UP or SCROLL_DOWN keys were pressed this tick
     *       (communicated via {@code pendingScrollUp/Down}).</li>
     *   <li>If yes, synthesise the appropriate {@code scrollDelta} and let the
     *       rest of the method handle it normally (we do NOT cancel).</li>
     *   <li>If no real scroll happened, we still check for pending synthetic
     *       scrolls from the keybinds and fire them.</li>
     * </ol>
     */
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void ratk_onScroll(long window, double xDelta, double yDelta, CallbackInfo ci) {
        // Drain any pending synthetic scroll events triggered by our keybinds.
        // These were queued by the tick handler after detecting a key press.
        if (pendingScrollUp > 0 && yDelta == 0.0) {
            pendingScrollUp--;
            fireScroll(1.0);
            ci.cancel(); // Handled synthetically; cancel the real (zero) event.
            return;
        }
        if (pendingScrollDown > 0 && yDelta == 0.0) {
            pendingScrollDown--;
            fireScroll(-1.0);
            ci.cancel();
            return;
        }
        // Real scroll event — let vanilla handle it normally.
    }

    /**
     * Fires a synthetic vertical scroll by invoking the game's built-in scroll
     * handling.  When a screen is open this routes through the screen's
     * {@code mouseScrolled()} callback; otherwise it changes the hotbar slot.
     */
    private void fireScroll(double delta) {
        if (minecraft.screen != null) {
            // Pass to the current screen.
            minecraft.screen.mouseScrolled(
                    minecraft.mouseHandler.xpos(),
                    minecraft.mouseHandler.ypos(),
                    0.0, delta);
        } else if (minecraft.player != null) {
            // No screen open — scroll the hotbar.
            int slots = 9;
            int current = minecraft.player.getInventory().selected;
            if (delta < 0) {
                minecraft.player.getInventory().selected = (current + 1) % slots;
            } else {
                minecraft.player.getInventory().selected = (current + slots - 1) % slots;
            }
        }
    }
}
