package com.minenash.rebindallthekeys.mixin;

import com.minenash.rebindallthekeys.KeyBindings;
import com.minenash.rebindallthekeys.client.ClientTickHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin into the base {@link Screen} class to add two features:
 *
 * <h3>1. Screen Primary / Secondary click keybinds</h3>
 * When the SCREEN_PRIMARY or SCREEN_SECONDARY key is pressed while a screen is
 * open, we simulate the corresponding mouse button press at the current cursor
 * position.  This lets players left-click / right-click screen elements using
 * any rebindable key instead of the physical mouse buttons.
 *
 * <h3>2. Drop Stack Modifier</h3>
 * Vanilla drops the entire stack when Ctrl+Q is pressed in the inventory.
 * This mod makes the modifier key rebindable.  We intercept {@code keyPressed()}
 * on every open screen: if the DROP_STACK_MODIFIER key is currently active AND
 * the user presses the vanilla "drop" key (Q / {@code keyDrop}), we simulate a
 * Ctrl+Q event by re-firing the drop key with {@code modifiers | CTRL}.
 *
 * <p><b>Target method:</b><br>
 * {@code Screen.keyPressed(int keyCode, int scanCode, int modifiers)} — returns
 * {@code boolean} (true if the event was consumed).
 *
 * <p><b>Injection point:</b> HEAD with cancellable {@link CallbackInfoReturnable}
 * so we can cancel and return {@code true} (event consumed) when we handle it.
 *
 * <p><b>Fabric parity:</b><br>
 * In Fabric (Yarn) the class is {@code Screen} (same name) and the method is
 * {@code keyPressed()}.  The logic is identical.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {

    /** GLFW modifier bit for the left or right Ctrl key. */
    private static final int CTRL_MODIFIER = org.lwjgl.glfw.GLFW.GLFW_MOD_CONTROL;

    /**
     * Injected at the HEAD of {@code Screen.keyPressed()}.
     *
     * <p>Handles both screen-click simulation and drop-stack modifier.
     */
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void ratk_screenKeyPressed(int keyCode, int scanCode, int modifiers,
                                       CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null || mc.player == null) return;

        Screen self = (Screen) (Object) this;

        // ------------------------------------------------------------------
        // Screen Primary (left-click simulation)
        // ------------------------------------------------------------------
        if (KeyBindings.SCREEN_PRIMARY.isDown()
                && KeyBindings.SCREEN_PRIMARY.consumeClick()) {
            // Get current cursor position from the mouse handler.
            double mx = mc.mouseHandler.xpos();
            double my = mc.mouseHandler.ypos();
            // Scale to GUI coordinates.
            double guiX = mx * self.width  / mc.getWindow().getScreenWidth();
            double guiY = my * self.height / mc.getWindow().getScreenHeight();

            self.mouseClicked(guiX, guiY, 0 /* left button */);
            cir.setReturnValue(true);
            cir.cancel();
            return;
        }

        // ------------------------------------------------------------------
        // Screen Secondary (right-click simulation)
        // ------------------------------------------------------------------
        if (KeyBindings.SCREEN_SECONDARY.isDown()
                && KeyBindings.SCREEN_SECONDARY.consumeClick()) {
            double mx = mc.mouseHandler.xpos();
            double my = mc.mouseHandler.ypos();
            double guiX = mx * self.width  / mc.getWindow().getScreenWidth();
            double guiY = my * self.height / mc.getWindow().getScreenHeight();

            self.mouseClicked(guiX, guiY, 1 /* right button */);
            cir.setReturnValue(true);
            cir.cancel();
            return;
        }

        // ------------------------------------------------------------------
        // Drop Stack Modifier
        // Re-fire Q as Ctrl+Q when the modifier is active.
        // ------------------------------------------------------------------
        if (ClientTickHandler.dropStackModActive) {
            // Check if the pressed key is the vanilla "drop item" key.
            com.mojang.blaze3d.platform.InputConstants.Key dropKey =
                    mc.options.keyDrop.getKey();
            if (dropKey.getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM
                    && dropKey.getValue() == keyCode) {
                // Re-deliver the event with the Ctrl modifier added.
                self.keyPressed(keyCode, scanCode, modifiers | CTRL_MODIFIER);
                cir.setReturnValue(true);
                cir.cancel();
            }
        }
    }
}
