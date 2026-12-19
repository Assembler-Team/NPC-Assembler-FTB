package net.to0pa.npc_assembler_ftb.client;

//? if fabric {
import dev.kikugie.fletching_table.fabric.Entrypoint;
import net.fabricmc.api.ClientModInitializer;

@Entrypoint
public final class NPCAssemblerFtbClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FtbBlockEditors.register();
        QuestPopup.register();
    }
}
//?}
