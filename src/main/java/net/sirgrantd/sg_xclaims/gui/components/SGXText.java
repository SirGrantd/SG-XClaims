package net.sirgrantd.sg_xclaims.gui.components;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ScreenEvent;

@OnlyIn(Dist.CLIENT)
public class SGXText {
    private int x;
    private int y;
    private String text;

    public SGXText(int x, int y, String text) {
        this.x = x;
        this.y = y;
        this.text = text;
    }

    public void renderText(ScreenEvent.Render.Post event) {
        int fontWidth = Minecraft.getInstance().font.width(text);
        int posX = x - fontWidth;
        int posY = y;

        event.getGuiGraphics().drawString(Minecraft.getInstance().font,
                text, posX, posY, 0xFFFFFF, false);
    }
}
