package com.siris.mixin;

import com.mojang.renderpearl.backend.api.GpuSurfaceBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.siris.VulkanPresenter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VulkanDevice.class)
abstract class SurfaceModeMixin {
    @Inject(method = "createSurface", at = @At("RETURN"))
    private void siris$surfaceMode(CallbackInfoReturnable<GpuSurfaceBackend> cir) {
        VulkanPresenter.surfaceCreated(cir.getReturnValue().isDXGI());
    }
}
