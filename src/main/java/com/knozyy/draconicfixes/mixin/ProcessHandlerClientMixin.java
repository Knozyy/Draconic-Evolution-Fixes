package com.knozyy.draconicfixes.mixin;

import com.brandon3055.brandonscore.client.ProcessHandlerClient;
import com.brandon3055.brandonscore.handlers.IProcess;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * BCore keeps client processes in plain ArrayLists that the render thread walks every tick. In singleplayer, server-side
 * code (e.g. TeleportUtils / Dislocator via DelayedTask.run) can add to them from the server thread; a racing add leaves
 * a null slot and the next client tick crashes with "process is null" (ProcessHandlerClient.onClientTick line 50).
 * Adds from any other thread are handed to BCore's own thread-safe sync queue, which the render thread drains first.
 */
@Mixin(value = ProcessHandlerClient.class, remap = false)
public abstract class ProcessHandlerClientMixin {

    @Inject(method = "addProcess", at = @At("HEAD"), cancellable = true)
    private static void draconicfixes$addOnRenderThread(IProcess process, CallbackInfo ci) {
        if (process == null) {
            ci.cancel();
        } else if (draconicfixes$offRenderThread()) {
            ProcessHandlerClient.syncTask(() -> ProcessHandlerClient.addProcess(process));
            ci.cancel();
        }
    }

    @Inject(method = "addPersistentProcess", at = @At("HEAD"), cancellable = true)
    private static void draconicfixes$addPersistentOnRenderThread(IProcess process, CallbackInfo ci) {
        if (process == null) {
            ci.cancel();
        } else if (draconicfixes$offRenderThread()) {
            ProcessHandlerClient.syncTask(() -> ProcessHandlerClient.addPersistentProcess(process));
            ci.cancel();
        }
    }

    private static boolean draconicfixes$offRenderThread() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft != null && !minecraft.isSameThread();
    }
}
