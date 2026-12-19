package net.to0pa.npc_assembler_ftb;

//? if forge {
/*import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.to0pa.npc_assembler_ftb.client.NPCAssemblerFtbForgeClient;

@Mod(NPCAssemblerFtb.MOD_ID)
public final class NPCAssemblerFtbForge {
    @SuppressWarnings("removal")
    public NPCAssemblerFtbForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        NPCAssemblerFtb.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            NPCAssemblerFtbForgeClient.init(modBus);
        }
    }
}
*///?}
