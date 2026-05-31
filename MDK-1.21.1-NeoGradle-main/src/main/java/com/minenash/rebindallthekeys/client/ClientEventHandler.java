package com.minenash.rebindallthekeys.client;

import com.minenash.rebindallthekeys.KeyBindings;
import com.minenash.rebindallthekeys.RebindAllTheKeys;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * Handles <em>MOD-bus</em> events that run during mod loading on the client.
 *
 * <p>The {@link EventBusSubscriber} annotation wires this class to the MOD bus
 * automatically for the CLIENT dist. The MOD bus fires registration events
 * (like {@link RegisterKeyMappingsEvent}) — it is separate from the GAME bus
 * which fires runtime events (like the tick event in {@link ClientTickHandler}).
 *
 * <p><b>Fabric equivalent:</b><br>
 * {@code KeyBindingHelper.registerKeyBinding()} called from a
 * {@code ClientModInitializer}.
 */
@EventBusSubscriber(modid = RebindAllTheKeys.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEventHandler {

    /**
     * Registers every {@link net.minecraft.client.KeyMapping} declared in
     * {@link KeyBindings} into the vanilla Controls screen registry.
     *
     * <p>This method is also added as a listener explicitly in
     * {@link com.minenash.rebindallthekeys.RebindAllTheKeys#RebindAllTheKeys}
     * as a safety net — having both the annotation and the explicit add is
     * harmless (NeoForge deduplicates them).
     */
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {

        // Movement toggles
        event.register(KeyBindings.SPRINT_TOGGLE);
        event.register(KeyBindings.SNEAK_TOGGLE);
        event.register(KeyBindings.FLY_TOGGLE);

        // Hotbar
        event.register(KeyBindings.HOTBAR_NEXT);
        event.register(KeyBindings.HOTBAR_PREV);

        // Screen interactions
        event.register(KeyBindings.SCREEN_PRIMARY);
        event.register(KeyBindings.SCREEN_SECONDARY);

        // Inventory / drop
        event.register(KeyBindings.DROP_STACK_MODIFIER);

        // Scroll
        event.register(KeyBindings.SCROLL_UP);
        event.register(KeyBindings.SCROLL_DOWN);

        // Menus / navigation
        event.register(KeyBindings.SERVER_SCREEN_REFRESH);
        event.register(KeyBindings.QUIT_MENU);

        // Render distance
        event.register(KeyBindings.RENDER_DISTANCE_INC);
        event.register(KeyBindings.RENDER_DISTANCE_DEC);

        // Gamemode
        event.register(KeyBindings.GAMEMODE_SURVIVAL);
        event.register(KeyBindings.GAMEMODE_CREATIVE);
        event.register(KeyBindings.GAMEMODE_ADVENTURE);
        event.register(KeyBindings.GAMEMODE_SPECTATOR);

        // Dismount
        event.register(KeyBindings.DISMOUNT);

        // Debug / F3 replacements
        event.register(KeyBindings.DEBUG_HITBOXES);
        event.register(KeyBindings.DEBUG_COPY_COORDS);
        event.register(KeyBindings.DEBUG_RELOAD_CHUNKS);
        event.register(KeyBindings.DEBUG_LIST_KEYBINDS);
        event.register(KeyBindings.DEBUG_TOGGLE_PROFILER);
        event.register(KeyBindings.DEBUG_PAUSE_GAME);
        event.register(KeyBindings.DEBUG_TOGGLE_FOG);
        event.register(KeyBindings.DEBUG_FPS_TPS);
        event.register(KeyBindings.DEBUG_PACKET_SIZE);
        event.register(KeyBindings.DEBUG_ITEM_NAMETAGS);
        event.register(KeyBindings.DEBUG_RELOAD_RESOURCES);
        event.register(KeyBindings.DEBUG_TOGGLE_GAMEMODE);

        RebindAllTheKeys.LOGGER.debug("[RebindAllTheKeys] Key mappings registered.");
    }

    // Static utility class — no instances.
    private ClientEventHandler() {}
}
