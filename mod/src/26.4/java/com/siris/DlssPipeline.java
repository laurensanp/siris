package com.siris;

import static com.siris.DlssUpscaler.NAMESPACE;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.ShaderSource;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import net.minecraft.resources.Identifier;

final class DlssPipeline {
    private static final ShaderSource SHADERS = new ShaderSource() {
        @Override
        public String getShader(Identifier id, ShaderType type) {
            return DlssUpscaler.shader(id.toString());
        }

        @Override
        public CachedIncludeSource getInclude(Identifier id) {
            return null;
        }

        @Override
        public void close() {
        }
    };

    private final RenderPipeline pipeline;
    private final RenderPassLayout passLayout;

    DlssPipeline(String name, BindGroupLayout layout, GpuFormat... formats) {
        ColorTargetState[] targets = new ColorTargetState[formats.length];
        for (int i = 0; i < formats.length; i++) {
            int mask = name.equals("clear_alpha") ? ColorTargetState.WRITE_ALPHA : ColorTargetState.WRITE_ALL;
            targets[i] = new ColorTargetState(Optional.empty(), mask);
        }
        RenderPipeline.Builder builder = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(NAMESPACE, "pipeline/" + name))
            .withVertexShader(Identifier.fromNamespaceAndPath(NAMESPACE, "fullscreen"))
            .withFragmentShader(Identifier.fromNamespaceAndPath(NAMESPACE, name))
            .withBindGroupLayout(layout)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withCull(false);
        for (int i = 0; i < targets.length; i++) {
            builder.withColorTargetState(i, targets[i]);
        }
        pipeline = builder.build();
        var pass = RenderPassLayout.builder("siris/" + name);
        var subpass = pass.withSubpass(name);
        for (GpuFormat format : formats) {
            subpass.withColorAttachment(pass.withAttachment(format));
        }
        passLayout = pass.build();
    }

    CompiledRenderPipeline compile() {
        try {
            return RenderSystem.getPipelineBuilder().compilePipeline(pipeline, passLayout.subpass(0), SHADERS).finishCompile();
        } catch (RuntimeException e) {
            Siris.LOGGER.error("SIRIS: pipeline {} failed", pipeline.getLocation(), e);
            return null;
        }
    }

    RenderPass begin(CommandEncoder encoder, GpuTextureView... views) {
        var descriptor = RenderPassDescriptor.builder(() -> pipeline.getLocation().toString(), passLayout);
        for (GpuTextureView view : views) {
            descriptor.withAttachment(view);
        }
        return encoder.createRenderPass(descriptor.build());
    }
}
