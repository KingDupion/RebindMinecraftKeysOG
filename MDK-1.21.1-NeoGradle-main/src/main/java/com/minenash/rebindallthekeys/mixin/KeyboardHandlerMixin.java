package com.minenash.rebindallthekeys.mixin;

import com.minenash.rebindallthekeys.KeyBindings;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin into {@link KeyboardHandler} to intercept raw GLFW key events and
 * trigger the F3 debug actions via our rebindable keybinds.
 *
 * <p>Vanilla F3+key combinations are processed inside {@code keyPress()} using
 * hard-coded GLFW key checks.  They are <em>not</em> exposed as {@code KeyMapping}
 * objects, so we cannot hook them via the standard keybind system.  Instead, we
 * inject at RETURN of {@code keyPress()} and, when one of our debug keybinds has
 * been consumed (i.e. the player pressed the bound key this frame), we call the
 * same internal Minecraft methods that the F3+key path calls.
 *
 * <p><b>Fabric parity:</b><br>
 * In Fabric (Yarn) this class is {@code KeyboardHandler} (same name) and the
 * method is {@code onKey()}.  The internal method calls are identical since they
 * target vanilla Minecraft methods using Mojang mappings in both ports.
 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {

    /** Shadow access to the owning Minecraft instance. */
    @Shadow @Final
    private Minecraft minecraft;

    /**
     * Runs after every raw key event ({@code GLFW_PRESS} or {@code GLFW_RELEASE}).
     * We only care about PRESS events ({@code action == GLFW.GLFW_PRESS}).
     *
     * <p>For each debug keybind, {@link net.minecraft.client.KeyMapping#consumeClick()}
     * returns {@code true} exactly once per key press, giving us single-fire
     * semantics identical to the original F3+key behaviour.
     */
    @Inject(method = "keyPress", at = @At("RETURN"))
    private void ratk_debugKeyPress(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        // Only act on key presses, not releases or repeats.
        if (action != GLFW.GLFW_PRESS) return;
        // Don't fire while a screen (chat, inventory, etc.) is open.
        if (minecraft.screen != null) return;
        if (minecraft.player == null) return;

        Options opts = minecraft.options;
        DebugScreenOverlay debugOverlay = minecraft.getDebugOverlay();

        // F3+B — toggle entity hitboxes
        if (KeyBindings.DEBUG_HITBOXES.consumeClick()) {
            boolean current = minecraft.getEntityRenderDispatcher().shouldRenderHitBoxes();
            minecraft.getEntityRenderDispatcher().setRenderHitBoxes(!current);
            debugMsg(current ? "debug.prefix + hitbox.off" : "debug.prefix + hitbox.on");
        }

        // F3+C — copy player coordinates to clipboard
        if (KeyBindings.DEBUG_COPY_COORDS.consumeClick()) {
            minecraft.keyboardHandler.copyPosition(false);
        }

        // F3+A — reload all chunks
        if (KeyBindings.DEBUG_RELOAD_CHUNKS.consumeClick()) {
            minecraft.levelRenderer.allChanged();
        }

        // F3+Q — print all keybinds to chat
        if (KeyBindings.DEBUG_LIST_KEYBINDS.consumeClick()) {
            debugOverlay.logKeybindings();
        }

        // F3+L — start / stop the profiler
        if (KeyBindings.DEBUG_TOGGLE_PROFILER.consumeClick()) {
            minecraft.debugClientMetricsStart(p -> {});
        }

        // F3+P — pause when focus is lost
        if (KeyBindings.DEBUG_PAUSE_GAME.consumeClick()) {
            opts.pauseOnLostFocus().set(!opts.pauseOnLostFocus().get());
        }

        // F3+F — cycle fog
        if (KeyBindings.DEBUG_TOGGLE_FOG.consumeClick()) {
            // Vanilla cycles through render distances in debug mode.
            // The simplest equivalent: notify the level renderer to update fog.
            minecraft.levelRenderer.allChanged();
        }

        // F3+H — toggle advanced item tooltips
        if (KeyBindings.DEBUG_ITEM_NAMETAGS.consumeClick()) {
            opts.advancedItemTooltips = !opts.advancedItemTooltips;
            opts.save();
        }

        // F3+T — reload resource packs
        if (KeyBindings.DEBUG_RELOAD_RESOURCES.consumeClick()) {
            minecraft.reloadResourcePacks();
        }

        // F3+N — switch to previous game mode
        if (KeyBindings.DEBUG_TOGGLE_GAMEMODE.consumeClick()) {
            minecraft.gameMode.toggleLastGameMode();
        }

        // F3+2 — FPS & TPS graph (just toggles the debug overlay detail level)
        if (KeyBindings.DEBUG_FPS_TPS.consumeClick()) {
            debugOverlay.cycleGraphType();
        }

        // F3+3 — packet size graph (another graph type cycle step)
        if (KeyBindings.DEBUG_PACKET_SIZE.consumeClick()) {
            debugOverlay.cycleGraphType();
        }
    }

    /** Convenience no-op for debug messages — expands when needed. */
    private static void debugMsg(String key) {
        // In the full Fabric original a chat/overlay message is sent.
        // For this port we keep it as a no-op to avoid requiring access to
        // private vanilla message-sending internals; the visual toggle feedback
        // is visible from the debug overlay itself.
    }
}
