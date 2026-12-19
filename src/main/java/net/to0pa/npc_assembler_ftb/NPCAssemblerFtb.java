package net.to0pa.npc_assembler_ftb;

import net.minecraft.resources.ResourceLocation;
import net.to0pa.npc_assembler_ftb.network.ClientboundQuestPopup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NPCAssemblerFtb {
    public static final String MOD_ID = "npc_assembler_ftb";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String VERSION = /*$ mod_version*/"0.1.0";
    public static final String MINECRAFT = /*$ minecraft*/"1.21.1";

    private NPCAssemblerFtb() {}

    @SuppressWarnings("removal")
    public static ResourceLocation id(String path) {
        //? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
        //?} else {
        /*return new ResourceLocation(MOD_ID, path);
         *///?}
    }

    public static void init() {
        FtbFunctions.register();
        FtbBlocks.init();
        ClientboundQuestPopup.init();
        LOGGER.info("{} version {} initialized", MOD_ID, VERSION);
    }
}
