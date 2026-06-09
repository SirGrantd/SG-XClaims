package net.sirgrantd.sg_xclaims.gui.components;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ScreenEvent;

@OnlyIn(Dist.CLIENT)
public class SGXImage {

    private final ResourceLocation texture;
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public SGXImage(ResourceLocation texture, int x, int y, int width, int height) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void renderWidget(ScreenEvent.Render.Post event) {
        event.getGuiGraphics().blit(texture, x, y, 0, 0, width, height, width, height);
    }

}
