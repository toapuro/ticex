package moffy.ticex.client.modules.avaritia;

import com.mojang.blaze3d.vertex.VertexConsumer;
import moffy.ticex.client.providers.ShaderProvider;
import moffy.ticex.client.providers.context.ItemRenderContext;
import moffy.ticex.client.providers.context.armor.RenderArmorPartContext;
import moffy.ticex.client.providers.context.tool.QuadRenderContext;
import moffy.ticex.client.providers.context.tool.RenderGenericContext;
import moffy.ticex.client.providers.renderer.IArmorPartRenderer;
import moffy.ticex.client.providers.renderer.IGenericRenderer;
import moffy.ticex.client.providers.renderer.IQuadRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.eventbus.api.IEventBus;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class TicEXCosmicShaderProvider {
    private static TicEXCosmicShader shader;

    public static void init(IEventBus eventBus) {
        shader = new TicEXCosmicShader();
        eventBus.addListener(shader::registerShader);
    }

    public static class Item implements ShaderProvider.Item {
        @Override
        public void prepareShader() {
        }

        @Override
        public void render(QuadRenderContext quadContext, IQuadRenderer renderer) {
            RenderType renderType = shader.getCosmicRenderType(ToolStack.from(quadContext.itemStack()).getPersistentData());
            VertexConsumer buffer = quadContext.renderContext().getBuffer(renderType);

            renderer.render(quadContext.renderContext(), quadContext.quad(), buffer);
        }

        @Override
        public void startRenderBatch(ToolStack toolStack, ItemRenderContext context) {
            RenderType renderType = shader.getCosmicRenderType(ToolStack.from(context.itemStack()).getPersistentData());
            context.bufferSource().getBuffer(renderType);

            // setup uniform
            shader.setupUniform(InventoryMenu.BLOCK_ATLAS,
                    context.displayContext() == ItemDisplayContext.GUI);
        }

        @Override
        public void endRenderBatch(ToolStack toolStack, ItemRenderContext context) {
        }
    }

    public static class Armor implements ShaderProvider.Armor {
        @Override
        public void prepareShader() {
        }

        @Override
        public void render(RenderArmorPartContext quadContext, IArmorPartRenderer renderer) {
            VertexConsumer buffer = quadContext.material().buffer(
                    quadContext.renderContext().bufferSource(),
                    (texture) -> shader.getCosmicRenderTypeArmor(texture, quadContext.persistentData())
            );

            shader.setupUniform(quadContext.material().atlasLocation(), false);

            renderer.render(
                    quadContext.renderContext(),
                    quadContext.model(),
                    buffer
            );
        }

    }

    public static class Generic implements ShaderProvider.Generic {

        @Override
        public void prepareShader() {
        }

        @Override
        public void render(RenderGenericContext context, IGenericRenderer renderer) {
            VertexConsumer vertexConsumer = context.bufferGetter().get(shader.getCosmicRenderType(context.persistentData()));

            shader.setupUniform(context.atlasLocation(), context.onGui(), context.persistentData());

            renderer.render(
                    vertexConsumer, context.renderContext(),
                    1.0f, 1.0f, 1.0f, 1.0f
            );
        }

    }
}
