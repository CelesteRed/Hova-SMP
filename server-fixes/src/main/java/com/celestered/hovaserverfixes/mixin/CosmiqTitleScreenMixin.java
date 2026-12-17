package com.celestered.hovaserverfixes.mixin;

import com.celestered.hovaserverfixes.PackVersion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cosmiq replaces the title screen with its own subclass (gg.cosmiq.mod.client.LumenTitleScreen) and lays the vanilla
 * buttons out itself, so the FancyMenu layout (config/fancymenu/customization/title_screen_layout.txt) with its
 * "Join Server" button and pack version label doesn't apply there. On Cosmiq's menu:
 * - the Realms button becomes "Join Server" (Cosmiq shows it like any other menu button);
 * - "Hova SMP v&lt;version&gt;" is drawn right above the Mojang copyright line (PackVersionBrandingMixin keeps that
 *   spot free in Cosmiq's layout).
 * The plain vanilla title screen is left to FancyMenu.
 */
@Mixin(value = TitleScreen.class, remap = false)
public abstract class CosmiqTitleScreenMixin extends Screen {
    @Unique private static final String COSMIQ_TITLE = "gg.cosmiq.mod.client.LumenTitleScreen";
    @Unique private static final String ADDRESS = "hova.ender.best";

    private CosmiqTitleScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private boolean hova$cosmiqMenu() {
        return COSMIQ_TITLE.equals(((Object) this).getClass().getName());
    }

    @ModifyArg(method = "createNormalMenuOptions",
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=menu.online")),
            at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;"),
            index = 0, require = 0, remap = false)
    private Component hova$joinLabel(Component original) {
        return hova$cosmiqMenu() ? Component.literal("Join Server") : original;
    }

    @ModifyArg(method = "createNormalMenuOptions",
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=menu.online")),
            at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;"),
            index = 1, require = 0, remap = false)
    private Button.OnPress hova$joinAction(Button.OnPress original) {
        if (!hova$cosmiqMenu()) return original;
        return button -> ConnectScreen.startConnecting(this, Minecraft.getInstance(), ServerAddress.parseString(ADDRESS),
                new ServerData("Hova SMP", ADDRESS, ServerData.Type.OTHER), false, null);
    }

    @Inject(method = "render", at = @At("TAIL"), require = 0, remap = false)
    private void hova$packVersion(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!hova$cosmiqMenu()) return;
        String label = PackVersion.cosmiqMenuLabel();
        if (label == null) return;
        // Same spot NeoForge uses for its first "above copyright" line.
        graphics.drawString(this.font, label, this.width - this.font.width(label) - 1,
                this.height - (10 + (this.font.lineHeight + 1)), 0xFFFFFFFF);
    }
}
