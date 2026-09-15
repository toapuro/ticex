package moffy.ticex.client.modules.draconicevolution;

import com.brandon3055.brandonscore.api.TechLevel;
import com.mojang.blaze3d.vertex.VertexConsumer;
import moffy.ticex.client.providers.ShaderProvider;
import moffy.ticex.client.providers.context.ItemRenderContext;
import moffy.ticex.client.providers.context.RenderContext;
import moffy.ticex.client.providers.context.armor.RenderArmorPartContext;
import moffy.ticex.client.providers.context.tool.QuadRenderContext;
import moffy.ticex.client.providers.context.tool.RenderGenericContext;
import moffy.ticex.client.providers.renderer.IArmorPartRenderer;
import moffy.ticex.client.providers.renderer.IGenericRenderer;
import moffy.ticex.client.providers.renderer.IQuadRenderer;
import moffy.ticex.lib.utils.TicEXDEUtils;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.data.ModifierIds;

import javax.annotation.Nullable;

public class TicEXDEShaderProvider {
    private static TicEXDEShader shader;

    public static void init(IEventBus eventBus) {
        shader = new TicEXDEShader();

        // register shaders
        shader.register(eventBus);
    }

    @Nullable
    public static TicEXDEShader getShader() {
        return shader;
    }

    public static class Item implements ShaderProvider.Item {

        private final RenderType renderType;
        @NotNull
        private final TechLevel techLevel;

        public Item(RenderType renderType, @NotNull TechLevel techLevel) {
            this.renderType = renderType;
            this.techLevel = techLevel;
        }

        @Override
        public void prepareShader() {
        }

        @Override
        public void render(QuadRenderContext context, IQuadRenderer renderer) {
            VertexConsumer buffer = context.renderContext().getBuffer(renderType);

            RenderContext renderContext = context.renderContext();
            renderer.render(
                    renderContext,
                    context.quad(),
                    buffer,
                    techLevel == TechLevel.CHAOTIC ? 0.9f : renderContext.red(),
                    renderContext.green(),
                    renderContext.blue(),
                    renderContext.alpha()
            );
        }

        @Override
        public void startRenderBatch(ToolStack toolStack, ItemRenderContext context) {
            context.bufferSource().getBuffer(renderType);

            // setup uniform
            shader.setupUniforms(techLevel, context.displayContext() == ItemDisplayContext.GUI ? 0.1f : 1.0f);
        }

        @Override
        public void endRenderBatch(ToolStack toolStack, ItemRenderContext context) {
        }
    }

    public static class Modifier implements ShaderProvider.Item {
        private final RenderType renderType;
        @Nullable
        private TechLevel techLevel;

        public Modifier() {
            renderType = shader.getModifierRenderType();
        }

        @Override
        public void prepareShader() {
            techLevel = null;
        }

        @Override
        public void render(QuadRenderContext quadContext, IQuadRenderer renderer) {
            VertexConsumer buffer = quadContext.renderContext().getBuffer(renderType);

            RenderContext renderContext = quadContext.renderContext();
            if (techLevel != null) {
                renderer.render(
                        renderContext,
                        quadContext.quad(),
                        buffer,
                        techLevel == TechLevel.CHAOTIC ? 0.9f : renderContext.red(),
                        renderContext.green(),
                        renderContext.blue(),
                        renderContext.alpha()
                );
            } else {
                renderer.render(
                        renderContext,
                        quadContext.quad(),
                        buffer
                );
            }
        }

        @Override
        public void startRenderBatch(ToolStack toolStack, ItemRenderContext context) {
            context.bufferSource().getBuffer(renderType);

            techLevel = TicEXDEUtils.getTechLevel(toolStack, ModifierIds.reinforced);

            // setup uniform
            shader.setupUniforms(techLevel, context.displayContext() == ItemDisplayContext.GUI ? 0.1f : 1.0f);

            if (context.displayContext() == ItemDisplayContext.GUI) {
                shader.getScaleUniform().glUniform1f(0.1f);
            }
        }

        @Override
        public void endRenderBatch(ToolStack toolStack, ItemRenderContext context) {
            techLevel = null;
        }
    }

    public static class Armor implements ShaderProvider.Armor {

        private final TechLevel techLevel;

        public Armor(@NotNull TechLevel techLevel) {
            this.techLevel = techLevel;
        }

        @Override
        public void prepareShader() {
        }

        @Override
        public void render(RenderArmorPartContext quadContext, IArmorPartRenderer renderer) {
            VertexConsumer buffer = quadContext.material().buffer(
                    quadContext.renderContext().bufferSource(),
                    shader::createArmorRenderType
            );
            shader.setupUniforms(techLevel, 0.1f);

            renderer.render(
                    quadContext.renderContext(),
                    quadContext.model(),
                    buffer
            );
        }
    }

    public static class Generic implements ShaderProvider.Generic {

        private final RenderType renderType;
        private final TechLevel techLevel;

        public Generic(RenderType renderType, TechLevel techLevel) {
            this.techLevel = techLevel;
            this.renderType = renderType;
        }

        @Override
        public void prepareShader() {

        }

        @Override
        public void render(RenderGenericContext context, IGenericRenderer renderer) {
            VertexConsumer buffer = context.bufferGetter().get(renderType);

            shader.setupUniforms(techLevel, context.onGui() ? 0.1f : 1.0f);

            renderer.render(
                    buffer, context.renderContext()
            );
        }

    }
}
