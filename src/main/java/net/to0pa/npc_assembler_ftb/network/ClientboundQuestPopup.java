package net.to0pa.npc_assembler_ftb.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.to0pa.npc_assembler.impl.network.NpcPacket;
import net.to0pa.npc_assembler.impl.network.PacketDistributor;
import net.to0pa.npc_assembler.impl.network.PacketRegistry;
import net.to0pa.npc_assembler_ftb.NPCAssemblerFtb;

// Shows the quest popup above the dialog box: NPC Assembler's item-request popup with the quest's shape and icon instead of the item slot.
public record ClientboundQuestPopup(boolean completed, long quest) implements NpcPacket {
    // written by hand: NPC Assembler's 1.20.1 StreamCodec backport has no VAR_LONG codec
    public static final StreamCodec<FriendlyByteBuf, ClientboundQuestPopup> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeBoolean(packet.completed());
                buf.writeVarLong(packet.quest());
            },
            buf -> new ClientboundQuestPopup(buf.readBoolean(), buf.readVarLong()));
    // the client handler is registered from client-only code (QuestPopup.register)
    public static final CustomPacketPayload.Type<ClientboundQuestPopup> TYPE = PacketRegistry.registerClientbound(
            ClientboundQuestPopup.class, new CustomPacketPayload.Type<>(NPCAssemblerFtb.id("quest_popup")), STREAM_CODEC);

    // Loads the class so the packet registers itself.
    public static void init() {}

    public static void send(ServerPlayer player, boolean completed, long quest) {
        PacketDistributor.sendToPlayer(player, new ClientboundQuestPopup(completed, quest));
    }

    @Override
    public CustomPacketPayload.Type<ClientboundQuestPopup> type() {
        return TYPE;
    }
}
