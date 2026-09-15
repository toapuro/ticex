package moffy.ticex.client.providers.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;

public class DefaultQuadRenderer implements IQuadRenderer {
    public static final DefaultQuadRenderer RENDERER = new DefaultQuadRenderer();

    @Override
    public void renderQuad(BakedQuad quad, VertexConsumer consumer, float red, float green, float blue, float alpha, PoseStack poseStack, int combinedLight, int combinedOverlay) {
        consumer.putBulkData(
                poseStack.last(),
                quad,
                red, green, blue,
                combinedLight, combinedOverlay
        );
    }
}
