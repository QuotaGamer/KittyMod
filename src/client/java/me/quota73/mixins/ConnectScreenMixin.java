package me.quota73.mixins;

import me.quota73.KittyMod;
import me.quota73.TimeFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.time.Instant;

@Mixin(ConnectScreen.class)
public class ConnectScreenMixin {

    @Inject(method = "connect*", at = @At("HEAD"), cancellable = true)
    private void connect(Minecraft minecraft, ServerAddress hostAndPort, ServerData server, TransferState transferState, CallbackInfo ci) {

        String host = hostAndPort.getHost().split(":")[0];

        if ((host.equalsIgnoreCase("hypixel.net") || host.equalsIgnoreCase("mc.hypixel.net")) && KittyMod.isBanned) {
            ci.cancel();

            minecraft.setScreenAndShow(new DisconnectedScreen(
                    new JoinMultiplayerScreen(new TitleScreen()),
                    Component.literal("Connecting to the server..."),
                    Component.empty(),
                    Component.literal("Cancel")
            ));
            new Thread(() -> {
                KittyMod.unsafeSleep(KittyMod.random.nextInt(350, 650));
                minecraft.execute(() -> minecraft.setScreenAndShow(new DisconnectedScreen(
                        new JoinMultiplayerScreen(new TitleScreen()),
                        Component.literal("Connection Lost"),
                        Component.literal("§cYou are temporarily banned for §f" + TimeFormat.secondsToFancy(KittyMod.banTime + 2591999 - Instant.now().getEpochSecond()) + "§c from this server!"
                                + "\n\n§7Reason: §fCheating through the use of unfair game advantages.\n§fFind out more: §b§nhttps://www.hypixel.net/appeal\n\n§7Ban ID: §f#" + KittyMod.banID + "\n§7Sharing your Ban ID may affect the processing of your appeal!")
                )));
            }).start();
        }
    }
}