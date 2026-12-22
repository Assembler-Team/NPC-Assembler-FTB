package net.to0pa.npc_assembler_ftb.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.macuguita.imgui.ImDrawList;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.resources.ResourceLocation;
import net.to0pa.npc_assembler.client.impl.dialog.ItemPopup;
import net.to0pa.npc_assembler.impl.network.clientbound.ClientboundItemPopup;
import net.to0pa.npc_assembler.impl.theme.Theme;
import net.to0pa.npc_assembler_ftb.client.QuestPopup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Turns NPC Assembler's item popup into the quest popup while QuestPopup is active: its texture, and the quest's shape
// and icon drawn where the item would be (the popup is shown with no item).
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
@Mixin(value = ItemPopup.class, remap = false)
public abstract class ItemPopupMixin {
    @Inject(method = "show", at = @At("HEAD"))
    private static void npc_assembler_ftb$forgetQuestOnShow(CallbackInfo ci) {
        QuestPopup.forget();
    }

    @Inject(method = "clear", at = @At("HEAD"))
    private static void npc_assembler_ftb$forgetQuestOnClear(CallbackInfo ci) {
        QuestPopup.forget();
    }

    @Inject(method = "textureOf", at = @At("HEAD"), cancellable = true)
    private static void npc_assembler_ftb$questTexture(Theme theme, ClientboundItemPopup.Kind kind,
                                                       CallbackInfoReturnable<ResourceLocation> cir) {
        if (QuestPopup.active()) {
            cir.setReturnValue(QuestPopup.texture());
        }
    }

    // right before the popup's clip rect is taken away (the first one: the finally block is copied for exceptions),
    // so the shape slides in with the popup and hides behind the dialog frame like the item
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/macuguita/imgui/ImDrawList;popClipRect()V", ordinal = 0))
    private static void npc_assembler_ftb$drawQuestShape(ImDrawList drawList, Theme theme, float boxX, float boxY, float alpha,
                                                         CallbackInfo ci, @Local(name = "unit") float unit,
                                                         @Local(name = "x") float x, @Local(name = "y") float y) {
        if (QuestPopup.active()) {
            QuestPopup.draw(drawList, theme, x, y, unit);
        }
    }
}
