package com.minenash.rebindallthekeys.client;

import com.minenash.rebindallthekeys.KeyBindings;
import com.minenash.rebindallthekeys.ModConfig;
import com.minenash.rebindallthekeys.RebindAllTheKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TickEvent;

/**
 * Handles <em>GAME-bus</em> events that fire every game tick at runtime.
 *
 * <p>This is the core loop of the mod. Every tick (post-phase, after vanilla
 * logic has run) it:
 * <ul>
 *   <li>Detects new key-press "clicks" for toggle keybinds via
 *       {@link net.minecraft.client.KeyMapping#consumeClick()}.</li>
 *   <li>Updates the static toggle-state booleans used by the mixin classes.</li>
 *   <li>For PERSISTENT mode: auto-deactivates sprint/sneak when the player stops.</li>
 *   <li>Handles "press once → execute command" keybinds (gamemode, render distance,
 *       dismount, quit, server refresh).</li>
 * </ul>
 *
 * <p><b>Fabric equivalent:</b> logic registered via
 * {@code ClientTickEvents.END_CLIENT_TICK.register(client -> ...)}.
 */
@EventBusSubscriber(modid = RebindAllTheKeys.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientTickHandler {

    // ------------------------------------------------------------------
    // Toggle state — read by the mixin classes (LocalPlayerMixin, MinecraftMixin).
    // All volatile so that read-modify-write from the tick thread is safe.
    // ------------------------------------------------------------------

    /** True when sprint-toggle / sprint-persistent is currently active. */
    public static volatile boolean sprintToggleActive  = false;

    /** True when sneak-toggle / sneak-persistent is currently active. */
    public static volatile boolean sneakToggleActive   = false;

    /** True when fly-toggle is currently active. */
    public static volatile boolean flyToggleActive     = false;

    /**
     * True when the DROP_STACK_MODIFIER key is currently held (or was toggled on).
     * Read by {@link com.minenash.rebindallthekeys.mixin.ScreenMixin}.
     */
    public static volatile boolean dropStackModActive  = false;

    // ------------------------------------------------------------------
    // Internal double-tap timing
    // ------------------------------------------------------------------
    private static long lastSprintKeyMs  = 0L;
    private static long lastJumpKeyMs    = 0L;
    private static final long DOUBLE_TAP_WINDOW_MS = 300L;

    // How many consecutive ticks the player has had near-zero horizontal velocity.
    private static int stoppedTicks = 0;
    private static final int PERSISTENT_STOP_THRESHOLD = 2;

    // ------------------------------------------------------------------
    // Tick event
    // ------------------------------------------------------------------

    /**
     * Fires at the END phase of the client tick — after vanilla keybind handling.
     * This means we can safely read the player state set by the current tick.
     */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        // Only act on the END phase (post-vanilla logic).
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        // Guard: player and level must exist (not in menu / loading screen).
        if (mc.player == null || mc.level == null) return;

        LocalPlayer player = mc.player;

        // Process keybinds in order of importance.
        handleSprintToggle(player);
        handleSneakToggle(player);
        handleFlyToggle(player);
        handleDropStackModifier();
        handleHotbarKeys(player, mc.options);
        handleGamemodeKeys(mc);
        handleRenderDistanceKeys(mc);
        handleMiscKeys(mc, player);
    }

    // ------------------------------------------------------------------
    // Sprint
    // ------------------------------------------------------------------

    private static void handleSprintToggle(LocalPlayer player) {
        ModConfig.SprintMode mode = ModConfig.SPRINT_MODE.get();
        if (mode == ModConfig.SprintMode.HOLD) {
            // Vanilla handles everything — ensure our state is cleared.
            sprintToggleActive = false;
            return;
        }

        // Detect a new click of the sprint-toggle key.
        if (KeyBindings.SPRINT_TOGGLE.consumeClick()) {
            sprintToggleActive = !sprintToggleActive;
            stoppedTicks = 0;
        }

        // PERSISTENT: deactivate when the player stops moving.
        if (mode == ModConfig.SprintMode.PERSISTENT && sprintToggleActive) {
            Vec3 vel = player.getDeltaMovement();
            boolean stopped = Math.abs(vel.x) < 0.005 && Math.abs(vel.z) < 0.005;
            stoppedTicks = stopped ? stoppedTicks + 1 : 0;
            if (stoppedTicks >= PERSISTENT_STOP_THRESHOLD) {
                sprintToggleActive = false;
                stoppedTicks = 0;
            }
        }

        // The actual application of sprint state is done in LocalPlayerMixin.aiStep()
        // so that it runs inside the player movement logic and takes priority.
    }

    // ------------------------------------------------------------------
    // Sneak
    // ------------------------------------------------------------------

    private static void handleSneakToggle(LocalPlayer player) {
        ModConfig.SneakMode mode = ModConfig.SNEAK_MODE.get();
        if (mode == ModConfig.SneakMode.HOLD) {
            sneakToggleActive = false;
            return;
        }

        if (KeyBindings.SNEAK_TOGGLE.consumeClick()) {
            if (mode == ModConfig.SneakMode.GROUNDED) {
                // In GROUNDED mode, the toggle only applies while on ground.
                // When not on ground the player must hold the sneak key physically.
                if (player.onGround()) {
                    sneakToggleActive = !sneakToggleActive;
                }
            } else {
                sneakToggleActive = !sneakToggleActive;
            }
        }

        // PERSISTENT: deactivate when the player stops.
        if (mode == ModConfig.SneakMode.PERSISTENT && sneakToggleActive) {
            Vec3 vel = player.getDeltaMovement();
            boolean stopped = Math.abs(vel.x) < 0.005 && Math.abs(vel.z) < 0.005;
            if (stopped) {
                sneakToggleActive = false;
            }
        }
    }

    // ------------------------------------------------------------------
    // Fly
    // ------------------------------------------------------------------

    private static void handleFlyToggle(LocalPlayer player) {
        ModConfig.FlyMode mode = ModConfig.FlyMode.HOLD;
        try {
            mode = ModConfig.FLY_MODE.get();
        } catch (Exception ignored) {}

        if (mode == ModConfig.FlyMode.HOLD) {
            flyToggleActive = false;
            return;
        }

        // Only allow fly toggle when the player CAN fly.
        if (!player.getAbilities().mayfly) {
            flyToggleActive = false;
            return;
        }

        if (KeyBindings.FLY_TOGGLE.consumeClick()) {
            flyToggleActive = !flyToggleActive;
            // The actual ability.flying flag is set in MinecraftMixin.
        }
    }

    // ------------------------------------------------------------------
    // Drop stack modifier
    // ------------------------------------------------------------------

    private static void handleDropStackModifier() {
        boolean requiresHold;
        try {
            requiresHold = ModConfig.DROP_STACK_REQUIRES_HOLD.get();
        } catch (Exception e) {
            requiresHold = true;
        }

        if (requiresHold) {
            // Read directly each tick — is the key currently held down?
            dropStackModActive = KeyBindings.DROP_STACK_MODIFIER.isDown();
        } else {
            // Toggle mode — click to activate, click again to deactivate.
            if (KeyBindings.DROP_STACK_MODIFIER.consumeClick()) {
                dropStackModActive = !dropStackModActive;
            }
        }
    }

    // ------------------------------------------------------------------
    // Hotbar
    // ------------------------------------------------------------------

    private static void handleHotbarKeys(LocalPlayer player, Options options) {
        // Cycle hotbar slot: next = scroll down, prev = scroll up in vanilla terms.
        while (KeyBindings.HOTBAR_NEXT.consumeClick()) {
            int slot = player.getInventory().selected;
            player.getInventory().selected = (slot + 1) % 9;
        }
        while (KeyBindings.HOTBAR_PREV.consumeClick()) {
            int slot = player.getInventory().selected;
            player.getInventory().selected = (slot + 8) % 9; // +8 mod 9 == -1 mod 9
        }
    }

    // ------------------------------------------------------------------
    // Gamemode
    // ------------------------------------------------------------------

    private static void handleGamemodeKeys(Minecraft mc) {
        if (KeyBindings.GAMEMODE_SURVIVAL.consumeClick())  sendCommand(mc, "gamemode survival");
        if (KeyBindings.GAMEMODE_CREATIVE.consumeClick())  sendCommand(mc, "gamemode creative");
        if (KeyBindings.GAMEMODE_ADVENTURE.consumeClick()) sendCommand(mc, "gamemode adventure");
        if (KeyBindings.GAMEMODE_SPECTATOR.consumeClick()) sendCommand(mc, "gamemode spectator");
    }

    // ------------------------------------------------------------------
    // Render distance
    // ------------------------------------------------------------------

    private static void handleRenderDistanceKeys(Minecraft mc) {
        Options opts = mc.options;
        if (KeyBindings.RENDER_DISTANCE_INC.consumeClick()) {
            int rd = opts.renderDistance().get();
            if (rd < 32) opts.renderDistance().set(rd + 1);
            mc.levelRenderer.allChanged();
        }
        if (KeyBindings.RENDER_DISTANCE_DEC.consumeClick()) {
            int rd = opts.renderDistance().get();
            if (rd > 2) opts.renderDistance().set(rd - 1);
            mc.levelRenderer.allChanged();
        }
    }

    // ------------------------------------------------------------------
    // Miscellaneous
    // ------------------------------------------------------------------

    private static void handleMiscKeys(Minecraft mc, LocalPlayer player) {
        // Dismount
        if (KeyBindings.DISMOUNT.consumeClick() && player.isPassenger()) {
            player.dismountVehicle();
        }

        // Quit / close menu
        if (KeyBindings.QUIT_MENU.consumeClick() && mc.screen != null) {
            mc.screen.onClose();
        }

        // Server screen refresh — sends the vanilla F5 key to the screen if open.
        // In the multiplayer screen, pressing F5 refreshes the server list.
        if (KeyBindings.SERVER_SCREEN_REFRESH.consumeClick() && mc.screen != null) {
            mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_F5, 0, 0);
        }
    }

    // ------------------------------------------------------------------
    // Public helpers used by mixin classes
    // ------------------------------------------------------------------

    /**
     * Returns whether the player should currently be sprinting based on the
     * configured sprint mode and toggle state.
     * Called from {@link com.minenash.rebindallthekeys.mixin.LocalPlayerMixin}.
     */
    public static boolean shouldBeSprinting() {
        ModConfig.SprintMode mode = ModConfig.SPRINT_MODE.get();
        return mode != ModConfig.SprintMode.HOLD && sprintToggleActive;
    }

    /**
     * Returns whether the player should currently be sneaking based on the
     * configured sneak mode and the player's physical state.
     * Called from {@link com.minenash.rebindallthekeys.mixin.LocalPlayerMixin}.
     *
     * @param player The local player — used to check ground / flight state for
     *               GROUNDED mode.
     */
    public static boolean shouldBeSneaking(LocalPlayer player) {
        ModConfig.SneakMode mode = ModConfig.SNEAK_MODE.get();
        return switch (mode) {
            case HOLD       -> false; // Vanilla handles it.
            case TOGGLE,
                 PERSISTENT -> sneakToggleActive;
            case GROUNDED   -> {
                if (player.onGround()) {
                    // On ground: use the toggle state.
                    yield sneakToggleActive;
                } else {
                    // Airborne / flying / swimming: require the physical shift key.
                    yield Minecraft.getInstance().options.keyShift.isDown();
                }
            }
        };
    }

    // ------------------------------------------------------------------
    // Utility
    // ------------------------------------------------------------------

    private static void sendCommand(Minecraft mc, String command) {
        if (mc.getConnection() != null) {
            mc.getConnection().sendCommand(command);
        }
    }

    // Static utility class — no instances.
    private ClientTickHandler() {}
}
