package com.knozyy.draconicfixes.mixin;

import com.brandon3055.brandonscore.client.ClientProxy;
import com.brandon3055.brandonscore.handlers.IProcess;
import com.brandon3055.brandonscore.handlers.ProcessHandler;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * DelayedTask.run ("run on the side I'm on") goes through proxy.runSidedProcess, and the client proxy always picks the
 * client handler, even when the caller is the integrated server's thread (teleports, Dislocator, Dislocator
 * Receptacle). Server work then runs on the render thread and races BCore's client lists (see
 * {@link ProcessHandlerClientMixin}). On the server thread, use the server handler, as a dedicated server already does.
 */
@Mixin(value = ClientProxy.class, remap = false)
public abstract class ClientProxyMixin {

    @Inject(method = "runSidedProcess", at = @At("HEAD"), cancellable = true)
    private void draconicfixes$runOnServerThread(IProcess process, CallbackInfo ci) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.isSameThread()) {
            ProcessHandler.addProcess(process);
            ci.cancel();
        }
    }
}
