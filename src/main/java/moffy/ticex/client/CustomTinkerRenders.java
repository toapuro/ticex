package moffy.ticex.client;

import com.mojang.blaze3d.vertex.PoseStack;
import moffy.ticex.TicEXConfig;
import moffy.ticex.client.models.TinkerModelMap;
import moffy.ticex.client.providers.ShaderProvider;
import moffy.ticex.client.providers.context.ItemRenderContext;
import moffy.ticex.client.render.ToolRenders.ShaderRenderSequence;
import moffy.ticex.client.shaders.RenderTask;
import moffy.ticex.client.shaders.TinkerShaderMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IToolPart;

import java.util.*;
import java.util.function.Function;

public class CustomTinkerRenders {
    public static final Map<Item, Function<BakedModel, BakedModel>> CUSTOM_MODELS = new HashMap<>();

    public static final TinkerShaderMap.Tool TOOL_SHADERS = new TinkerShaderMap.Tool();
    public static final TinkerShaderMap.Armor ARMOR_SHADERS = new TinkerShaderMap.Armor();
    public static final TinkerShaderMap.Generic GENERIC_SHADERS = new TinkerShaderMap.Generic();
    public static final TinkerModelMap EXTRA_ARMOR_MODELS = new TinkerModelMap();


    public static boolean shouldRenderWithShader(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof IModifiable &&
                TicEXConfig.USE_SHADER.get() && !CustomTinkerRenders.CUSTOM_MODELS.containsKey(stack.getItem());
    }

    public static Map<MaterialVariantId, ShaderProvider.Item> collectShadersForMaterials(ItemStack itemStack) {
        Map<MaterialVariantId, ShaderProvider.Item> shaderProviders = new HashMap<>();

        Item item = itemStack.getItem();
        if (item instanceof IModifiable) {
            ToolStack tool = ToolStack.from(itemStack);
            if (!CustomTinkerRenders.TOOL_SHADERS.isToolTarget(tool)) {
                return Collections.emptyMap();
            }

            for (MaterialVariant material : tool.getMaterials()) {
                ShaderProvider.Item provider = CustomTinkerRenders.TOOL_SHADERS.getShaderProvider(material.getId());
                if (provider != null) shaderProviders.put(material.getId(), provider);
            }
        } else if (item instanceof IToolPart toolPart) {
            MaterialVariantId material = toolPart.getMaterial(itemStack);
            ShaderProvider.Item provider = CustomTinkerRenders.TOOL_SHADERS.getShaderProvider(material);
            if (provider == null) {
                return Collections.emptyMap();
            }
            shaderProviders.put(material, provider);
        } else {
            return Collections.emptyMap();
        }

        return shaderProviders;
    }

    public static Map<ModifierId, ShaderProvider.Item> collectShadersForModifiers(ItemStack itemStack) {
        Map<ModifierId, ShaderProvider.Item> shaderProviders = new HashMap<>();

        Item item = itemStack.getItem();
        if (item instanceof IModifiable) {
            ToolStack tool = ToolStack.from(itemStack);

            for (ModifierEntry modifierEntry : tool.getModifierList()) {
                ModifierId modifierId = modifierEntry.getId();
                ShaderProvider.Item shaderProvider = CustomTinkerRenders.TOOL_SHADERS.getShaderProvider(modifierId);
                if (shaderProvider != null) shaderProviders.put(modifierId, shaderProvider);
            }
        }

        return shaderProviders;
    }

    @SuppressWarnings({"deprecation", "UnstableApiUsage"})
    public static void renderItemModel(
            ItemStack pItemStack,
            ToolStack pToolStack,
            PoseStack pPoseStack,
            BakedModel pModel,
            ItemRenderContext itemRenderContext,
            boolean pLeftHand,
            QuadShadingProcessor shadingProcessor
    ) {
        List<ShaderRenderSequence> renderSequences = new ArrayList<>();

        pPoseStack.pushPose();

        pModel = ForgeHooksClient.handleCameraTransforms(
                pPoseStack,
                pModel,
                itemRenderContext.displayContext(),
                pLeftHand
        );
        pPoseStack.translate(-0.5F, -0.5F, -0.5F);

        for (BakedModel model : pModel.getRenderPasses(pItemStack, true)) {
            for (RenderType renderType : model.getRenderTypes(pItemStack, true)) {
                RandomSource randomSource = RandomSource.create();

                for (Direction direction : Direction.values()) {
                    randomSource.setSeed(42L);
                    renderSequences.addAll(shadingProcessor.processQuads(renderType, model.getQuads(null, direction, randomSource)));
                }

                randomSource.setSeed(42L);
                renderSequences.addAll(shadingProcessor.processQuads(renderType, model.getQuads(null, null, randomSource)));
            }
        }

        List<ShaderRenderSequence> renderBatches = new ArrayList<>();

        ShaderRenderSequence batch = null;
        for (ShaderRenderSequence sequence : renderSequences) {
            ShaderProvider.Item shaderProvider = sequence.shaderProvider();
            if (batch == null || shaderProvider != batch.shaderProvider()) {
                batch = new ShaderRenderSequence(shaderProvider, new ArrayList<>());
                renderBatches.add(batch);
            }
            batch.renderTasks().addAll(sequence.renderTasks());
        }

        renderBatches.forEach(sequence -> {
            ShaderProvider.Item shaderProvider = sequence.shaderProvider();
            if(shaderProvider != null) shaderProvider.startRenderBatch(pToolStack, itemRenderContext);
            sequence.renderTasks().forEach(RenderTask::render);
            if(shaderProvider != null) shaderProvider.endRenderBatch(pToolStack, itemRenderContext);
        });

        pPoseStack.popPose();
    }

    @FunctionalInterface
    public interface QuadShadingProcessor {
        List<ShaderRenderSequence> processQuads(RenderType renderType, List<BakedQuad> quads);
    }
}
