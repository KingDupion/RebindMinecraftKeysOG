package com.minenash.rebindallthekeys;

import com.minenash.rebindallthekeys.client.ClientEventHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Main mod class — the {@code @Mod} annotation is NeoForge's equivalent of
 * Fabric's {@code ModInitializer} / {@code fabric.mod.json} entry-point system.
 *
 * <p>NeoForge instantiates this class during mod loading and injects the
 * {@link IEventBus} for this mod (the "MOD bus"), and the {@link ModContainer}
 * which we use to register our client-side config.
 *
 * <p>All client-only work (key mapping registration, tick handling) is guarded
 * by {@code Dist.CLIENT} in the respective subscriber classes so that this mod
 * can be placed on a server without crashing.
 */
@Mod(RebindAllTheKeys.MOD_ID)
public class RebindAllTheKeys {

    public static final String MOD_ID = "rebindallthekeys";

    /** Logger — use this throughout the mod instead of System.out. */
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    /**
     * Constructor called by NeoForge during mod loading.
     *
     * @param modEventBus  The MOD event bus — used for registration events such as
     *                     {@link net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent}.
     * @param modContainer Provides access to this mod's container, used to register
     *                     the client config spec.
     */
    public RebindAllTheKeys(IEventBus modEventBus, ModContainer modContainer) {

        // Register the NeoForge client config.
        // This generates   runs/client/config/rebindallthekeys-client.toml
        // after the first runClient launch.
        modContainer.registerConfig(ModConfig.Type.CLIENT, com.minenash.rebindallthekeys.ModConfig.SPEC);

        // Register client-side mod-bus events (key mapping registration).
        // The @EventBusSubscriber annotation on ClientEventHandler handles the wiring
        // automatically when running on the client — but we also explicitly call
        // addListener here for clarity and to ensure it works even when the annotation
        // processor is not scanning this package.
        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(ClientEventHandler::onRegisterKeyMappings);
        }

        LOGGER.info("[RebindAllTheKeys] Mod loaded on {} side.", FMLEnvironment.dist);
    }
}
