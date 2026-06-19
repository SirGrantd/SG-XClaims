package net.sirgrantd.sg_xclaims.gui;

import dev.ftb.mods.ftbchunks.client.gui.ChunkScreen;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.ScreenWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.sirgrantd.sg_economy.SGEconomyMod;
import net.sirgrantd.sg_economy.api.EconomyEventProvider;
import net.sirgrantd.sg_economy.internal.EconomyServices;
import net.sirgrantd.sg_xclaims.configs.ClientConfig;
import net.sirgrantd.sg_xclaims.gui.components.SGXImage;
import net.sirgrantd.sg_xclaims.gui.components.SGXText;

@EventBusSubscriber({ Dist.CLIENT })
public class SGXClaimGUI {
    private static final ResourceLocation DISPLAY_VIEW = ResourceLocation.fromNamespaceAndPath(
            SGEconomyMod.MOD_ID, "textures/gui/display_view_default.png");

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        EconomyEventProvider economy = EconomyServices.get();
        Player player = Minecraft.getInstance().player;

        if (player != null && ModList.get().isLoaded("sg_economy")) {
            String currencyString = "0";

            if (economy.isDecimalSystem()) {
                currencyString = String.format("%.2f", economy.getBalance(player));
            } else {
                currencyString = String.format("%d", economy.getBalanceAsInt(player));
            }

            Screen currentScreen = event.getScreen();

            if (currentScreen instanceof ScreenWrapper wrapper) {
                BaseScreen ftbScreen = wrapper.getGui();
                if (ftbScreen instanceof ChunkScreen) {
                    ResourceLocation display = DISPLAY_VIEW;

                    int ftbScreenPosX = ftbScreen.getX();
                    int ftbScreenPosY = ftbScreen.getY();

                    int displayWidth = 96;
                    int displayHeight = 24;

                    int displayPosX = (ftbScreenPosX - 100) + ClientConfig.xDisplayCurrency;
                    int displayPosY = ftbScreenPosY + ClientConfig.yDisplayCurrency;

                    int fontPosX = (displayPosX + displayWidth - 5);
                    int fontPosY = displayPosY + (displayHeight / 2) - 4;

                    SGXImage displayImage = new SGXImage(display, displayPosX, displayPosY, displayWidth,
                            displayHeight);
                    displayImage.renderWidget(event);

                    SGXText displayText = new SGXText(fontPosX, fontPosY, currencyString);
                    displayText.renderText(event);
                }
            }
        }
    }
}