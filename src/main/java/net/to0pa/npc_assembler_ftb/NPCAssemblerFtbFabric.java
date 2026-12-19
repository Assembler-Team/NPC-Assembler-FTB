package net.to0pa.npc_assembler_ftb;

//? if fabric {
import dev.kikugie.fletching_table.fabric.Entrypoint;
import net.fabricmc.api.ModInitializer;

@Entrypoint
public final class NPCAssemblerFtbFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        NPCAssemblerFtb.init();
    }
}
//?}
