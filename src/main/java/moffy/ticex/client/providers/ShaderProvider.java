package moffy.ticex.client.providers;

import moffy.ticex.client.providers.context.ItemRenderContext;
import moffy.ticex.client.providers.context.armor.RenderArmorPartContext;
import moffy.ticex.client.providers.context.tool.QuadRenderContext;
import moffy.ticex.client.providers.context.tool.RenderGenericContext;
import moffy.ticex.client.providers.renderer.IArmorPartRenderer;
import moffy.ticex.client.providers.renderer.IGenericRenderer;
import moffy.ticex.client.providers.renderer.IQuadRenderer;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public interface ShaderProvider<RENDER_CONTEXT, RENDERER> {
    void prepareShader();
    void render(RENDER_CONTEXT context, RENDERER renderer);

    interface Item extends ShaderProvider<QuadRenderContext, IQuadRenderer> {
        void startRenderBatch(ToolStack toolStack, ItemRenderContext context);
        void endRenderBatch(ToolStack toolStack, ItemRenderContext context);
    }

    interface Armor extends ShaderProvider<RenderArmorPartContext, IArmorPartRenderer> {
    }
    interface Generic extends ShaderProvider<RenderGenericContext, IGenericRenderer> {
    }
}
