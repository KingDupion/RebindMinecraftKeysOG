package com.minenash.rebindallthekeys;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * NeoForge client config for RebindAllTheKeys.
 *
 * <p>NeoForge's {@link ModConfigSpec} system generates a TOML file at:
 * {@code runs/client/config/rebindallthekeys-client.toml}
 *
 * <p>This class is registered in {@link RebindAllTheKeys#RebindAllTheKeys} via
 * {@code modContainer.registerConfig(ModConfig.Type.CLIENT, ModConfig.SPEC)}.
 *
 * <p><b>How it is used:</b><br>
 * {@link com.minenash.rebindallthekeys.client.ClientTickHandler} reads these values
 * every tick to determine which movement mode is active. The mixin classes also
 * query these values to decide whether to apply toggle/persistent/grounded states.
 */
public final class ModConfig {

    // ------------------------------------------------------------------
    // Mode enums
    // ------------------------------------------------------------------

    /**
     * Controls how the Sprint Toggle key behaves.
     * <ul>
     *   <li>{@code HOLD} — vanilla behavior; hold sprint key to sprint.</li>
     *   <li>{@code TOGGLE} — press SPRINT_TOGGLE once to start, once to stop.</li>
     *   <li>{@code PERSISTENT} — activates sprint; auto-deactivates when the player
     *       stops moving (no forward input for two ticks).</li>
     * </ul>
     */
    public enum SprintMode { HOLD, TOGGLE, PERSISTENT }

    /**
     * Controls how the Sneak Toggle key behaves.
     * <ul>
     *   <li>{@code HOLD} — vanilla behavior.</li>
     *   <li>{@code TOGGLE} — press once to sneak, press again to un-sneak.</li>
     *   <li>{@code PERSISTENT} — sneak while moving, release when still.</li>
     *   <li>{@code GROUNDED} — acts as TOGGLE while the player is on the ground,
     *       but acts as HOLD (requires key to be physically held) when flying or
     *       swimming — replicating the original mod's "Grounded" feature.</li>
     * </ul>
     */
    public enum SneakMode { HOLD, TOGGLE, PERSISTENT, GROUNDED }

    /**
     * Controls how the Fly Toggle key behaves.
     * <ul>
     *   <li>{@code HOLD} — hold FLY_TOGGLE to stay flying (not very useful on
     *       its own, but consistent with the other modes).</li>
     *   <li>{@code TOGGLE} — press once to start flying, once to stop.</li>
     * </ul>
     */
    public enum FlyMode { HOLD, TOGGLE }

    // ------------------------------------------------------------------
    // Config spec builder
    // ------------------------------------------------------------------

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // Sprint
    public static final ModConfigSpec.EnumValue<SprintMode> SPRINT_MODE;
    // Sneak
    public static final ModConfigSpec.EnumValue<SneakMode>  SNEAK_MODE;
    // Fly
    public static final ModConfigSpec.EnumValue<FlyMode>    FLY_MODE;
    // Double-tap options
    public static final ModConfigSpec.BooleanValue DOUBLE_TAP_SPRINT;
    public static final ModConfigSpec.BooleanValue DOUBLE_TAP_FLY;
    // Drop stack modifier — when true the DROP_STACK_MODIFIER key must be held
    // for the Q key to drop the entire stack.
    public static final ModConfigSpec.BooleanValue DROP_STACK_REQUIRES_HOLD;

    /** The fully-built spec — passed to NeoForge during mod construction. */
    public static final ModConfigSpec SPEC;

    static {
        BUILDER.comment(
                "RebindAllTheKeys client configuration.",
                "This file is auto-generated on first game launch.",
                "Edit and save it, then reload resources (F3+T) or restart the game."
        ).push("movement");

        SPRINT_MODE = BUILDER
                .comment(
                        "Sprint key behaviour.",
                        "  HOLD       - Hold the sprint key to sprint (vanilla default).",
                        "  TOGGLE     - Press SPRINT_TOGGLE once to sprint; press again to stop.",
                        "  PERSISTENT - Sprint while moving; stop sprinting automatically when still."
                )
                .defineEnum("sprintMode", SprintMode.HOLD);

        SNEAK_MODE = BUILDER
                .comment(
                        "Sneak key behaviour.",
                        "  HOLD       - Hold the sneak key to sneak (vanilla default).",
                        "  TOGGLE     - Press SNEAK_TOGGLE once to sneak; press again to stand.",
                        "  PERSISTENT - Sneak while moving; un-sneak automatically when still.",
                        "  GROUNDED   - Toggle mode on the ground; hold mode when flying/swimming."
                )
                .defineEnum("sneakMode", SneakMode.HOLD);

        FLY_MODE = BUILDER
                .comment(
                        "Fly key behaviour (requires mayfly ability — Creative / Spectator).",
                        "  HOLD   - Hold the fly key to stay flying.",
                        "  TOGGLE - Press FLY_TOGGLE once to fly; press again to land."
                )
                .defineEnum("flyMode", FlyMode.HOLD);

        BUILDER.pop();
        BUILDER.push("gameplay");

        DOUBLE_TAP_SPRINT = BUILDER
                .comment("Allow double-tapping the forward key to start sprinting.")
                .define("doubleTapSprint", true);

        DOUBLE_TAP_FLY = BUILDER
                .comment("Allow double-tapping the jump key to fly (Creative/Spectator).")
                .define("doubleTapFly", true);

        DROP_STACK_REQUIRES_HOLD = BUILDER
                .comment(
                        "When true, the DROP_STACK_MODIFIER key must be held while pressing Q",
                        "to drop the entire stack. When false, the modifier key acts as a",
                        "toggle and any Q press drops the stack while it is active."
                )
                .define("dropStackRequiresHold", true);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    // Static utility class — no instances.
    private ModConfig() {}
}
