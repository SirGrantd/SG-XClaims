package net.sirgrantd.sg_xclaims.network.toast;

import net.minecraft.client.Minecraft;

public class ClientToastHandler {
    public static void exibirToast(int amount, double priceTotal, ClaimToast.MessageType type) {
        Minecraft mc = Minecraft.getInstance();
        mc.getToasts().addToast(new ClaimToast(amount, priceTotal, type));
    }
}