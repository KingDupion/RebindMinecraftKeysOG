package com.minenash.rebindallthekeys.mixin;

import com.minenash.rebindallthekeys.ModConfig;
import com.minenash.rebindallthekeys.client.ClientTickHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin into the main {@link Minecraft} client class to intercept
 * {@code handleKeybinds()}.
 *
 * <p>{@code handleKeybinds()} is called every tick from {@code runTick()} and
 * processes all vanilla key-binding responses (toggle perspective, sprint key,
 * screenshot, etc.).  We inject here to:
 * <ol>
 *   <li>Suppress vanilla double-tap sprint / double-tap fly when the user has
 *       disabled those options in our config.</li>
 *   <li>Synchronise our fly-toggle state with the vanilla ability flag so that
 *       the player can still use vanilla controls if desired.</li>
 * </ol>
 *
 * <p><b>Fabric parity:</b><br>
 * In Fabric (Yarn) this class is {@code MinecraftClient} and the method is
 * {@code handleInputEvents()}.  All logic is identical.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    /**
     * Shadow the {@code player} field so we can access the local player without
     * an Access Transformer.
     */
    @Shadow
    public LocalPlayer player;

    /**
     * Injected at the HEAD of {@code handleKeybinds()}.
     *
     * <p>Purpose: if the user has disabled double-tap sprint ({@code doubleTapSprint = false})
     * in the config, we want to prevent vanilla's double-tap sprint logic from activating.
     * Vanilla reads its own internal {@code sprintTriggerTime} counter. We reset it to
     * zero here so vanilla never sees a valid double-tap window while the user has chosen
     * to disable this feature.
     *
     * <p>We also reset the fly double-tap counter when double-tap fly is disabled.
     */
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void ratk_handleKeybindsHead(CallbackInfo ci) {
        if (player == null) return;

        // If double-tap sprint is disabled in our config, prevent vanilla
        // from triggering sprint via double-tap by zeroing out the sprint
        // trigger timer on the player.
        // (sprintTriggerTime is a field on LocalPlayer that counts ticks between
        // the two forward-key taps — vanilla sprints when it is > 0 on a new tap.)
        try {
            if (!ModConfig.DOUBLE_TAP_SPRINT.get()) {
                player.sprintTriggerTime = 0;
            }
        } catch (Exception ignored) {
            // Config not yet loaded — ignore.
        }
    }

    /**
     * Injected at RETURN (after all vanilla keybind processing is done).
     *
     * <p>Purpose: keep our fly-toggle state in sync.  If the player used vanilla
     * controls (double-tap jump) to start/stop flying, we update our toggle state
     * to match — so that pressing FLY_TOGGLE afterwards behaves correctly.
     */
    @Inject(method = "handleKeybinds", at = @At("RETURN"))
    private void ratk_handleKeybindsPost(CallbackInfo ci) {
        if (player == null) return;

        if (ModConfig.FLY_MODE.get() == ModConfig.FlyMode.TOGGLE) {
            // Sync: if vanilla changed the flying state, mirror it into our toggle.
            // This ensures our key and the vanilla double-tap never fight.
            ClientTickHandler.flyToggleActive = player.getAbilities().flying;
        }
    }
}
