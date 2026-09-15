package moffy.ticex.client.render;

import moffy.ticex.client.providers.ShaderProvider;
import moffy.ticex.client.providers.context.ItemRenderContext;
import moffy.ticex.client.providers.context.RenderContext;
import moffy.ticex.client.providers.context.tool.QuadRenderContext;
import moffy.ticex.client.providers.renderer.DefaultQuadRenderer;
import moffy.ticex.client.shaders.RenderTask;
import moffy.ticex.client.shaders.ShaderBakedQuad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ToolRenders {
    public static List<QuadRenderContext> createQuadContexts(
            RenderType renderType,
            List<BakedQuad> pQuads,
            ItemRenderContext itemRenderContext
    ) {
        ItemColors itemColors = Minecraft.getInstance().getItemColors();

        ItemStack pItemStack = itemRenderContext.itemStack();

        List<QuadRenderContext> renderContexts = new ArrayList<>();

        // prepare contexts
        for (BakedQuad bakedQuad : pQuads) {
            int overridedColor = -1;

            if (!pItemStack.isEmpty() && bakedQuad.isTinted()) {
                overridedColor = itemColors.getColor(pItemStack, bakedQuad.getTintIndex());
            }

            // calculate quad color
            float r = overridedColor != -1 ? ((float) ((overridedColor >> 16) & 255) / 255.0F) : 1.0f;
            float g = overridedColor != -1 ? ((float) ((overridedColor >> 8) & 255) / 255.0F) : 1.0f;
            float b = overridedColor != -1 ? ((float) (overridedColor & 255) / 255.0F) : 1.0f;

            RenderContext renderContext = new RenderContext(
                    itemRenderContext.bufferSource(),
                    r, g, b, 1.0f,
                    itemRenderContext.poseStack(),
                    itemRenderContext.combinedLight(),
                    itemRenderContext.combinedOverlay()
            );
            QuadRenderContext context = new QuadRenderContext(
                    itemRenderContext.itemStack(),
                    renderType,
                    renderContext,
                    bakedQuad
            );

            renderContexts.add(context);
        }

        return renderContexts;
    }

    public static List<ShaderRenderSequence> buildRenderSequences(List<QuadRenderContext> contexts, @Nullable ToolStack toolStack) {

        List<ShaderRenderSequence> sequences = new ArrayList<>();

        ShaderRenderSequence sequence = null;
        for (QuadRenderContext context : contexts) {
            BakedQuad quad = context.quad();
            ShaderProvider.Item shaderProvider = quad instanceof ShaderBakedQuad shaderToolQuad ? shaderToolQuad.getShaderProvider() : null;

            if (sequence == null || sequence.shaderProvider != shaderProvider) {
                sequence = new ShaderRenderSequence(shaderProvider, new ArrayList<>());
                sequences.add(sequence);
            }

            RenderTask materialRenderTask = buildMaterialRenderTask(context);
            sequence.renderTasks.add(materialRenderTask);

            if (toolStack != null && context.itemStack().getItem() instanceof IModifiable) {
                RenderTask modifierRenderTask = buildModifierRenderTask(context);
                if(modifierRenderTask != null) {
                    sequence.renderTasks.add(modifierRenderTask);
                }
            }
        }

        return sequences;
    }

    public static RenderTask buildMaterialRenderTask(QuadRenderContext context) {
        BakedQuad bakedQuad = context.quad();

        if (!(bakedQuad instanceof ShaderBakedQuad shaderBakedQuad)) {
            return RenderTask.createQuadTask(context, DefaultQuadRenderer.RENDERER);
        }

        ShaderProvider.Item provider = shaderBakedQuad.getShaderProvider();

        if (provider == null) {
            return RenderTask.createQuadTask(context, DefaultQuadRenderer.RENDERER);
        }

        // overlay
        return RenderTask.createTask(() -> provider.render(context, DefaultQuadRenderer.RENDERER));
    }

    @Nullable
    public static RenderTask buildModifierRenderTask(QuadRenderContext context) {
        BakedQuad bakedQuad = context.quad();

        if (!(bakedQuad instanceof ShaderBakedQuad shaderBakedQad)) {
            return null;
        }

        ShaderProvider.Item provider = shaderBakedQad.getShaderProvider();

        if (provider == null) {
            // normal modifier
            return RenderTask.createQuadTask(context, DefaultQuadRenderer.RENDERER);
        }

        // overlay
        return RenderTask.createTask(() -> provider.render(context, DefaultQuadRenderer.RENDERER));
    }

    public record ShaderRenderSequence(ShaderProvider.Item shaderProvider, List<RenderTask> renderTasks) {}
}
