package com.minenash.rebindallthekeys.mixin;

import com.minenash.rebindallthekeys.ModConfig;
import com.minenash.rebindallthekeys.client.ClientTickHandler;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin into {@link LocalPlayer} to apply sprint / sneak / fly toggle states
 * inside the player's per-tick movement logic.
 *
 * <p><b>Why here?</b><br>
 * {@code LocalPlayer.aiStep()} is where vanilla reads the player's input state
 * ({@link Input#shiftKeyDown} for sneak, {@code player.isSprinting()} for sprint)
 * and acts on it. By injecting at {@code HEAD} and {@code RETURN} we can force
 * the correct state <em>before</em> vanilla reads it (sneak) and <em>after</em>
 * vanilla sets it (sprint), guaranteeing our toggle wins.
 *
 * <p><b>Fabric parity note:</b><br>
 * In Fabric (Yarn mappings) the same class is called {@code ClientPlayerEntity}
 * and the method is also {@code tickMovement()}.  The logic is identical;
 * only the import changed to the Mojang-mapped name.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    /**
     * Shadow the {@code input} field so we can read / write the current-frame
     * keyboard input state without needing an Access Transformer.
     * {@code Input} holds booleans like {@code shiftKeyDown}, {@code jumping}, etc.
     */
    @Shadow
    public Input input;

    // ------------------------------------------------------------------
    // HEAD injection — apply sneak state BEFORE vanilla reads it
    // ------------------------------------------------------------------

    /**
     * Runs at the very beginning of {@code aiStep()} before any vanilla movement
     * code. If our sneak mode (TOGGLE, PERSISTENT, or GROUNDED) says we should
     * be sneaking, we force {@code input.shiftKeyDown = true}.
     *
     * <p>Vanilla reads {@code input.shiftKeyDown} in {@code aiStep()} to set the
     * player's crouching state, so modifying it here is sufficient.
     */
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void ratk_applySneak(CallbackInfo ci) {
        if (ModConfig.SNEAK_MODE.get() == ModConfig.SneakMode.HOLD) return;

        LocalPlayer self = (LocalPlayer) (Object) this;
        if (ClientTickHandler.shouldBeSneaking(self)) {
            // Force the sneak flag on before vanilla processes movement.
            this.input.shiftKeyDown = true;
        }
    }

    // ------------------------------------------------------------------
    // RETURN injection — apply sprint state AFTER vanilla sets it
    // ------------------------------------------------------------------

    /**
     * Runs at the very end of {@code aiStep()}, after all vanilla movement logic.
     * If our sprint mode (TOGGLE or PERSISTENT) is active, we call
     * {@code setSprinting(true)} to override whatever vanilla decided.
     *
     * <p>We inject at RETURN rather than HEAD for sprint because vanilla may call
     * {@code setSprinting(false)} mid-method (e.g. when the player is in water or
     * hits an obstacle), and we want our state to be the final word.
     *
     * <p>Note: {@code setSprinting(true)} itself does NOT check food level or other
     * conditions — those checks happen inside vanilla BEFORE calling setSprinting.
     * To keep full parity with vanilla (e.g. can't sprint while starving), we also
     * guard on {@code canSprint()} which performs those checks.
     */
    @Inject(method = "aiStep", at = @At("RETURN"))
    private void ratk_applySprint(CallbackInfo ci) {
        if (!ClientTickHandler.shouldBeSprinting()) return;

        LocalPlayer self = (LocalPlayer) (Object) this;

        // Only override sprint if vanilla's conditions are met (not hungry, etc.).
        // canSprint() is a vanilla method — if it returns false, we honour that.
        if (self.canSprint()) {
            self.setSprinting(true);
        } else {
            // Player can't sprint (e.g. too hungry) — cancel persistent/toggle mode
            // so the user is not confused by a key that appears active but does nothing.
            ClientTickHandler.sprintToggleActive = false;
        }
    }

    // ------------------------------------------------------------------
    // RETURN injection — apply fly toggle state AFTER vanilla
    // ------------------------------------------------------------------

    /**
     * If fly toggle is active and the player has {@code mayfly}, forces the
     * {@code abilities.flying} flag on. This mirrors the effect of the vanilla
     * double-tap-jump flight toggle, but controlled by our keybind.
     *
     * <p>Injected at RETURN so it runs after any vanilla flight-start/stop logic
     * in {@code aiStep()}.
     */
    @Inject(method = "aiStep", at = @At("RETURN"))
    private void ratk_applyFly(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (ClientTickHandler.flyToggleActive && self.getAbilities().mayfly) {
            self.getAbilities().flying = true;
        } else if (!ClientTickHandler.flyToggleActive
                && ModConfig.FLY_MODE.get() == ModConfig.FlyMode.TOGGLE
                && self.getAbilities().flying) {
            // When fly toggle was turned off, land the player.
            self.getAbilities().flying = false;
        }
    }
}
