package moffy.ticex.client.shaders;

import moffy.ticex.client.providers.ShaderProvider;
import net.minecraft.client.renderer.block.model.BakedQuad;

public class ShaderBakedQuad extends BakedQuad {

    private final ShaderProvider.Item shaderProvider;

    public ShaderBakedQuad(BakedQuad original, ShaderProvider.Item shaderProvider) {
        super(
                original.getVertices(),
                original.getTintIndex(),
                original.getDirection(),
                original.getSprite(),
                original.isShade()
        );
        this.shaderProvider = shaderProvider;
    }

    public ShaderProvider.Item getShaderProvider() {
        return shaderProvider;
    }
}
