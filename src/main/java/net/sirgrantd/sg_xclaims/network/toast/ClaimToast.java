package net.sirgrantd.sg_xclaims.network.toast;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import net.sirgrantd.sg_economy.api.EconomyEventProvider;
import net.sirgrantd.sg_economy.api.SGEconomyApi;
import net.sirgrantd.sg_xclaims.SGXClaimsMod;

public class ClaimToast implements Toast {
    private final Component title;
    private final Component subtitle;

    public enum MessageType {
        BUY_CLAIM, SELL_CLAIM, BUY_LOAD, SELL_LOAD, ERROR
    }

    public enum ErrorsType {
        NOT_ENOUGH_MONEY, OTHER
    }

    private static final ResourceLocation CUSTOM_ICON = ResourceLocation.fromNamespaceAndPath(SGXClaimsMod.MOD_ID,
            "textures/gui/toast_icon.png");

    public ClaimToast(int amount, double priceTotal, MessageType type) {
        boolean isPlural = amount > 1;

        EconomyEventProvider economy = SGEconomyApi.get();

        switch (type) {
            case BUY_CLAIM -> {
                String priceFormatted = String.format("%.2f", priceTotal);

                if (!economy.isDecimalSystem()) {
                    priceFormatted = String.format("%d", (int) Math.round(priceTotal));
                }

                String titleKey = isPlural ? "sg_xclaims.claim.success_title_buy_claim.plural"
                        : "sg_xclaims.claim.success_title_buy_claim";
                String subtitleKey = "sg_xclaims.claim.success_buy";

                this.title = isPlural ? Component.translatable(titleKey, amount).withStyle(ChatFormatting.GREEN)
                        : Component.translatable(titleKey).withStyle(ChatFormatting.GREEN);
                this.subtitle = Component.translatable(subtitleKey, priceFormatted);
            }
            case SELL_CLAIM -> {
                String priceFormatted = String.format("%.2f", priceTotal);

                if (!economy.isDecimalSystem()) {
                    priceFormatted = String.format("%d", (int) Math.round(priceTotal));
                }

                String titleKey = isPlural ? "sg_xclaims.claim.success_title_unclaim.plural"
                        : "sg_xclaims.claim.success_title_unclaim";
                String subtitleKey = "sg_xclaims.claim.success_sell";

                this.title = isPlural ? Component.translatable(titleKey, amount).withStyle(ChatFormatting.GREEN)
                        : Component.translatable(titleKey).withStyle(ChatFormatting.GREEN);
                this.subtitle = Component.translatable(subtitleKey, priceFormatted);
            }
            case BUY_LOAD -> {
                String priceFormatted = String.format("%.2f", priceTotal);

                if (!economy.isDecimalSystem()) {
                    priceFormatted = String.format("%d", (int) Math.round(priceTotal));
                }

                String titleKey = isPlural ? "sg_xclaims.claim.success_title_buy_load.plural"
                        : "sg_xclaims.claim.success_title_buy_load";
                String subtitleKey = "sg_xclaims.claim.success_buy";

                this.title = isPlural ? Component.translatable(titleKey, amount).withStyle(ChatFormatting.GREEN)
                        : Component.translatable(titleKey).withStyle(ChatFormatting.GREEN);
                this.subtitle = Component.translatable(subtitleKey, priceFormatted);
            }
            case SELL_LOAD -> {
                String priceFormatted = String.format("%.2f", priceTotal);

                if (!economy.isDecimalSystem()) {
                    priceFormatted = String.format("%d", (int) Math.round(priceTotal));
                }

                String titleKey = isPlural ? "sg_xclaims.claim.success_title_sell_load.plural"
                        : "sg_xclaims.claim.success_title_sell_load";
                String subtitleKey = "sg_xclaims.claim.success_sell";

                this.title = isPlural ? Component.translatable(titleKey, amount).withStyle(ChatFormatting.GREEN)
                        : Component.translatable(titleKey).withStyle(ChatFormatting.GREEN);
                this.subtitle = Component.translatable(subtitleKey, priceFormatted);
            }
            case ERROR -> {
                this.title = Component.translatable("sg_xclaims.claim.error_title").withStyle(ChatFormatting.RED);
                this.subtitle = Component.translatable("sg_xclaims.claim.error_enough_money");
            }
            default -> throw new IllegalArgumentException("Error: " + type);
        }
    }

    @Override
    public Visibility render(GuiGraphics guiGraphics, ToastComponent toastComponent, long timeSinceLastVisible) {
        guiGraphics.blitSprite(ResourceLocation.withDefaultNamespace(
                "toast/advancement"), 0, 0,
                this.width(), this.height());

        guiGraphics.drawString(toastComponent.getMinecraft().font, this.title, 30, 7, 0xFFFFFF, false);
        guiGraphics.drawString(toastComponent.getMinecraft().font, this.subtitle, 30, 18, 0xAAAAAA, false);

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        guiGraphics.blit(CUSTOM_ICON,
                8, 8,
                16, 16,
                0.0F, 0.0F,
                16, 16,
                16, 16);

        RenderSystem.disableBlend();
        return timeSinceLastVisible >= 5000L ? Visibility.HIDE : Visibility.SHOW;
    }
}