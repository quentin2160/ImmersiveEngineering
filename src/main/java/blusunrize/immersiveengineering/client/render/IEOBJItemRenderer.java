/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.api.client.compat.RecordingBufferSource;
import blusunrize.immersiveengineering.api.client.ieobj.DefaultCallback;
import blusunrize.immersiveengineering.api.client.ieobj.IEOBJCallback;
import blusunrize.immersiveengineering.api.client.ieobj.ItemCallback;
import blusunrize.immersiveengineering.api.client.utils.QuadRenderCompat;
import blusunrize.immersiveengineering.api.utils.Color4;
import blusunrize.immersiveengineering.client.models.obj.SpecificIEOBJModel;
import blusunrize.immersiveengineering.client.models.obj.SpecificIEOBJModel.ShadedQuads;
import blusunrize.immersiveengineering.client.utils.IERenderTypes;
import blusunrize.immersiveengineering.client.utils.InvertingVertexBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Transformation;
import malte0811.modelsplitter.model.Group;
import malte0811.modelsplitter.model.MaterialLibrary.OBJMaterial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;

/**
 * Renders IEOBJ items with animated groups (drill, revolver, ...). 26.1: this is a special item model renderer
 * instead of a BlockEntityWithoutLevelRenderer.
 */
public class IEOBJItemRenderer implements SpecialModelRenderer<IEOBJItemRenderer.Argument>
{
	public static final IEOBJItemRenderer INSTANCE = new IEOBJItemRenderer();

	public record Argument(
			ItemStack stack, ItemDisplayContext context, SpecificIEOBJModel<?> model, @Nullable LivingEntity holder
	)
	{
	}

	@Override
	public void submit(
			@Nullable Argument argument, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
			boolean hasFoil, int outlineColor
	)
	{
		if(argument==null)
			return;
		RecordingBufferSource buffers = new RecordingBufferSource();
		renderByItem(argument.stack(), argument.context(), new PoseStack(), buffers, light, overlay, argument.model(), argument.holder());
		buffers.submitTo(poseStack, collector);
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output)
	{
	}

	@Nullable
	@Override
	public Argument extractArgument(ItemStack stack)
	{
		return null;
	}

	public <T> void renderByItem(
			ItemStack stack, ItemDisplayContext transformType, PoseStack matrixStackIn, MultiBufferSource bufferIn,
			int combinedLightIn, int combinedOverlayIn, SpecificIEOBJModel<T> model, @Nullable LivingEntity entity
	)
	{
		ItemCallback<T> callback;
		{
			IEOBJCallback<T> baseCallback = model.getCallback();
			if(baseCallback instanceof ItemCallback<T> itemCB)
				callback = itemCB;
			else
				callback = DefaultCallback.cast();
		}
		float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Set<String> visible = new HashSet<>();
		for(String g : model.getGroups().keySet())
			if(callback.shouldRenderGroup(model.getKey(), g, null))
				visible.add(g);
		Vector3fc baseTransformScale = model.getBaseTransforms(transformType).scale();
		if(baseTransformScale.x()*baseTransformScale.y()*baseTransformScale.z() < 0)
		{
			MultiBufferSource oldBufferIn = bufferIn;
			bufferIn = type -> new InvertingVertexBuffer(4, oldBufferIn.getBuffer(type));
		}
		for(List<String> groups : callback.getSpecialGroups(stack, transformType, entity))
		{
			Transformation mat = callback.getTransformForGroups(stack, groups, transformType, entity, partialTicks);
			matrixStackIn.pushPose();
			matrixStackIn.mulPose(mat.getMatrix());
			renderQuadsForGroups(groups, model, callback, stack, matrixStackIn, bufferIn, visible,
					combinedLightIn, combinedOverlayIn);
			matrixStackIn.popPose();
		}
		renderQuadsForGroups(List.copyOf(visible), model, callback, stack, matrixStackIn,
				bufferIn, visible, combinedLightIn, combinedOverlayIn);
	}

	private <T> void renderQuadsForGroups(List<String> groups, SpecificIEOBJModel<T> model, ItemCallback<T> callback,
										  ItemStack stack, PoseStack matrix, MultiBufferSource buffer,
										  Set<String> visible, int light, int overlay)
	{
		List<ShadedQuads> quadsByLayer = new ArrayList<>();
		for(String groupName : groups)
		{
			Group<OBJMaterial> group = model.getGroups().get(groupName);
			if(visible.contains(groupName)&&callback.shouldRenderGroup(model.getKey(), groupName, null))
				quadsByLayer.addAll(model.addQuadsForGroup(groupName, group, true)
						.stream().filter(Objects::nonNull).toList());
			visible.remove(groupName);
		}
		matrix.pushPose();
		for(ShadedQuads quadsForLayer : quadsByLayer)
		{
			boolean bright = callback.areGroupsFullbright(stack, groups);
			RenderType baseType;
			// item OBJ textures live on the items atlas in 26.1, block textures on the blocks atlas
			Identifier atlas = quadsForLayer.quadsInLayer().isEmpty()?TextureAtlas.LOCATION_ITEMS:
					quadsForLayer.quadsInLayer().getFirst().materialInfo().sprite().atlasLocation();
			Color4 color = quadsForLayer.layer().getColor();
			if(bright)
				baseType = IERenderTypes.getFullbrightTranslucent(atlas);
			else if(quadsForLayer.layer().isTranslucent()||color.a() < 1)
				baseType = RenderTypes.entityTranslucent(atlas);
			else
				baseType = RenderTypes.entityCutout(atlas);
			RenderType actualType = quadsForLayer.layer().getRenderType(baseType);
			VertexConsumer builder = buffer.getBuffer(actualType);
			for(BakedQuad quad : quadsForLayer.quadsInLayer())
				QuadRenderCompat.putQuad(builder, matrix.last(), quad, color.r(), color.g(), color.b(), color.a(), light, overlay);
			matrix.scale(1.0005F, 1.0005F, 1.0005F);
		}
		matrix.popPose();
	}
}
