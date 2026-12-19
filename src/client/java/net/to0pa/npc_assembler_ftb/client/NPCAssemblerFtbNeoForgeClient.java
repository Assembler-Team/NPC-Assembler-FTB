package net.to0pa.npc_assembler_ftb.client;

//? if neoforge {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.to0pa.npc_assembler_ftb.NPCAssemblerFtb;

@EventBusSubscriber(modid = NPCAssemblerFtb.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class NPCAssemblerFtbNeoForgeClient {
    private NPCAssemblerFtbNeoForgeClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        FtbBlockEditors.register();
        QuestPopup.register();
    }
}
*///?}
