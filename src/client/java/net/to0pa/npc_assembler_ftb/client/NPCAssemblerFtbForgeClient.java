package net.to0pa.npc_assembler_ftb.client;

//? if forge {
/*import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class NPCAssemblerFtbForgeClient {
    private NPCAssemblerFtbForgeClient() {
    }

    // Called from the mod constructor on the client only.
    public static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            FtbBlockEditors.register();
            QuestPopup.register();
        }));
    }
}
*///?}
