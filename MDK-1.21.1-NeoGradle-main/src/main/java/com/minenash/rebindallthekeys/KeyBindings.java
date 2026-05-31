package com.minenash.rebindallthekeys;

import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/**
 * Central registry for every {@link KeyMapping} added by this mod.
 *
 * <p><b>Fabric → NeoForge mapping:</b><br>
 * Fabric: {@code net.minecraft.client.option.KeyBinding}  (Yarn name)<br>
 * NeoForge: {@code net.minecraft.client.KeyMapping}        (Mojang name)<br>
 * They are the same obfuscated class — only the development-mapping name differs.
 *
 * <p>Mouse-button keybinds use the four-argument constructor with
 * {@link InputConstants.Type#MOUSE}. Keyboard keybinds can use either that
 * constructor with {@link InputConstants.Type#KEYSYM} or the convenient three-
 * argument shorthand that defaults to KEYSYM.
 *
 * <p>All keybinds are registered into the game in
 * {@link com.minenash.rebindallthekeys.client.ClientEventHandler#onRegisterKeyMappings}.
 */
public final class KeyBindings {

    /** Controls screen category label. Translated in en_us.json. */
    public static final String CATEGORY = "category.rebindallthekeys";

    // ------------------------------------------------------------------
    // Movement toggles
    // ------------------------------------------------------------------

    /** Toggle sprint on/off (or activate persistent-sprint).
     *  Only active when sprintMode != HOLD in the config. */
    public static final KeyMapping SPRINT_TOGGLE = new KeyMapping(
            "key.rebindallthekeys.sprint_toggle",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** Toggle sneak on/off.
     *  Active when sneakMode is TOGGLE, PERSISTENT, or GROUNDED. */
    public static final KeyMapping SNEAK_TOGGLE = new KeyMapping(
            "key.rebindallthekeys.sneak_toggle",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** Toggle fly on/off (requires the player to have the mayfly ability).
     *  Active when flyMode is TOGGLE. */
    public static final KeyMapping FLY_TOGGLE = new KeyMapping(
            "key.rebindallthekeys.fly_toggle",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    // ------------------------------------------------------------------
    // Hotbar
    // ------------------------------------------------------------------

    /** Switch to the next hotbar slot (scroll-right equivalent). */
    public static final KeyMapping HOTBAR_NEXT = new KeyMapping(
            "key.rebindallthekeys.hotbar_next",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** Switch to the previous hotbar slot (scroll-left equivalent). */
    public static final KeyMapping HOTBAR_PREV = new KeyMapping(
            "key.rebindallthekeys.hotbar_prev",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    // ------------------------------------------------------------------
    // Screen interactions
    // ------------------------------------------------------------------

    /** Left-click the focused slot / element in any GUI screen.
     *  Defaults to mouse button 0 (left click). */
    public static final KeyMapping SCREEN_PRIMARY = new KeyMapping(
            "key.rebindallthekeys.screen_primary",
            InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_LEFT,
            CATEGORY);

    /** Right-click the focused slot / element in any GUI screen.
     *  Defaults to mouse button 1 (right click). */
    public static final KeyMapping SCREEN_SECONDARY = new KeyMapping(
            "key.rebindallthekeys.screen_secondary",
            InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_RIGHT,
            CATEGORY);

    // ------------------------------------------------------------------
    // Inventory / drop
    // ------------------------------------------------------------------

    /** When held, Q drops the entire stack instead of a single item.
     *  (Replaces the hardcoded Ctrl+Q shortcut.) */
    public static final KeyMapping DROP_STACK_MODIFIER = new KeyMapping(
            "key.rebindallthekeys.drop_stack_modifier",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    // ------------------------------------------------------------------
    // Scroll aliases
    // ------------------------------------------------------------------

    /** Scroll up (e.g. in a container / hotbar). */
    public static final KeyMapping SCROLL_UP = new KeyMapping(
            "key.rebindallthekeys.scroll_up",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** Scroll down. */
    public static final KeyMapping SCROLL_DOWN = new KeyMapping(
            "key.rebindallthekeys.scroll_down",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    // ------------------------------------------------------------------
    // Menus / navigation
    // ------------------------------------------------------------------

    /** Refresh the server list or multiplayer screen (normally F5). */
    public static final KeyMapping SERVER_SCREEN_REFRESH = new KeyMapping(
            "key.rebindallthekeys.server_screen_refresh",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F5,
            CATEGORY);

    /** Close / quit the current screen (ESC always works too). */
    public static final KeyMapping QUIT_MENU = new KeyMapping(
            "key.rebindallthekeys.quit_menu",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_ESCAPE,
            CATEGORY);

    // ------------------------------------------------------------------
    // Render distance
    // ------------------------------------------------------------------

    /** Increase render distance by one step. */
    public static final KeyMapping RENDER_DISTANCE_INC = new KeyMapping(
            "key.rebindallthekeys.render_distance_inc",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** Decrease render distance by one step. */
    public static final KeyMapping RENDER_DISTANCE_DEC = new KeyMapping(
            "key.rebindallthekeys.render_distance_dec",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    // ------------------------------------------------------------------
    // Gamemode selection (requires cheats / operator)
    // ------------------------------------------------------------------

    public static final KeyMapping GAMEMODE_SURVIVAL = new KeyMapping(
            "key.rebindallthekeys.gamemode_survival",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    public static final KeyMapping GAMEMODE_CREATIVE = new KeyMapping(
            "key.rebindallthekeys.gamemode_creative",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    public static final KeyMapping GAMEMODE_ADVENTURE = new KeyMapping(
            "key.rebindallthekeys.gamemode_adventure",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    public static final KeyMapping GAMEMODE_SPECTATOR = new KeyMapping(
            "key.rebindallthekeys.gamemode_spectator",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    // ------------------------------------------------------------------
    // Dismount
    // ------------------------------------------------------------------

    /** Dismount a vehicle / entity.
     *  Defaults to Left Shift (same as vanilla, but now rebindable). */
    public static final KeyMapping DISMOUNT = new KeyMapping(
            "key.rebindallthekeys.dismount",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT,
            CATEGORY);

    // ------------------------------------------------------------------
    // Debug / F3 replacements
    // All default to UNKNOWN — bind them in Controls to use them.
    // ------------------------------------------------------------------

    /** F3+B — toggle entity hitbox rendering. */
    public static final KeyMapping DEBUG_HITBOXES = new KeyMapping(
            "key.rebindallthekeys.debug_hitboxes",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+C — copy exact player coordinates to clipboard. */
    public static final KeyMapping DEBUG_COPY_COORDS = new KeyMapping(
            "key.rebindallthekeys.debug_copy_coords",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+A — reload chunks. */
    public static final KeyMapping DEBUG_RELOAD_CHUNKS = new KeyMapping(
            "key.rebindallthekeys.debug_reload_chunks",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+Q — list key bindings in chat. */
    public static final KeyMapping DEBUG_LIST_KEYBINDS = new KeyMapping(
            "key.rebindallthekeys.debug_list_keybinds",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+L — start / stop the profiler. */
    public static final KeyMapping DEBUG_TOGGLE_PROFILER = new KeyMapping(
            "key.rebindallthekeys.debug_toggle_profiler",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+P — pause game when focus is lost. */
    public static final KeyMapping DEBUG_PAUSE_GAME = new KeyMapping(
            "key.rebindallthekeys.debug_pause_game",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+F — cycle through fog distances. */
    public static final KeyMapping DEBUG_TOGGLE_FOG = new KeyMapping(
            "key.rebindallthekeys.debug_toggle_fog",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+2 — show FPS & TPS graph. */
    public static final KeyMapping DEBUG_FPS_TPS = new KeyMapping(
            "key.rebindallthekeys.debug_fps_tps",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+3 — show packet size & ping. */
    public static final KeyMapping DEBUG_PACKET_SIZE = new KeyMapping(
            "key.rebindallthekeys.debug_packet_size",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+H — toggle advanced item tooltips. */
    public static final KeyMapping DEBUG_ITEM_NAMETAGS = new KeyMapping(
            "key.rebindallthekeys.debug_item_nametags",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+T — reload resource packs. */
    public static final KeyMapping DEBUG_RELOAD_RESOURCES = new KeyMapping(
            "key.rebindallthekeys.debug_reload_resources",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    /** F3+N — switch to previous game mode. */
    public static final KeyMapping DEBUG_TOGGLE_GAMEMODE = new KeyMapping(
            "key.rebindallthekeys.debug_toggle_gamemode",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    // Private constructor — this is a static utility class.
    private KeyBindings() {}
}
