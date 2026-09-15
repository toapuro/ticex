package moffy.ticex.client.shaders;

import moffy.ticex.client.providers.context.tool.QuadRenderContext;
import moffy.ticex.client.providers.renderer.IQuadRenderer;

public class RenderTask {
    private final Runnable renderDispatcher;

    RenderTask(Runnable renderDispatcher) {
        this.renderDispatcher = renderDispatcher;
    }

    public static RenderTask createTask(Runnable renderDispatcher) {
        return new RenderTask(renderDispatcher);
    }

    public static RenderTask createQuadTask(QuadRenderContext context, IQuadRenderer quadRenderer) {
        return new RenderTask(() -> quadRenderer.render(context));
    }

    public void render() {
        renderDispatcher.run();
    }
}
