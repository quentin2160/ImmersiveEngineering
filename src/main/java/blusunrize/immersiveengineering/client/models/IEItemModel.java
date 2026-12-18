/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models;

import com.mojang.blaze3d.vertex.PoseStack;
import blusunrize.immersiveengineering.client.models.obj.GeneralIEOBJModel;
import blusunrize.immersiveengineering.client.models.obj.SpecificIEOBJModel;
import blusunrize.immersiveengineering.client.render.IEOBJItemRenderer;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

/**
 * Item model for items using IE's dynamic models ({@code "type": "immersiveengineering:model"}).
 * Static quads come from {@link BakedIEModel#getItemQuads}, dynamic IEOBJ models (animated groups) are drawn by a
 * special renderer.
 */
public class IEItemModel implements ItemModel
{
	private final BakedIEModel model;
	private final ModelRenderProperties properties;
	private final Matrix4fc transformation;

	public IEItemModel(BakedIEModel model, ModelRenderProperties properties, Matrix4fc transformation)
	{
		this.model = model;
		this.properties = properties;
		this.transformation = transformation;
	}

	public BakedIEModel getModel()
	{
		return model;
	}

	/**
	 * Applies the same transformations an item layer of this model gets when rendered
	 */
	public void applyTransform(PoseStack.Pose pose, ItemDisplayContext context)
	{
		ItemTransforms customTransforms = model.getTransforms();
		(customTransforms!=null?customTransforms: properties.transforms()).getTransform(context).apply(context.leftHand(), pose);
		pose.mulPose(transformation);
	}

	@Override
	public void update(
			ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
			@Nullable ClientLevel level, @Nullable ItemOwner owner, int seed
	)
	{
		LivingEntity holder = owner==null?null: owner.asLivingEntity();
		ItemStackRenderState.LayerRenderState layer = output.newLayer();
		output.appendModelIdentityElement(this);
		output.appendModelIdentityElement(item);
		if(item.hasFoil())
		{
			layer.setFoilType(FoilType.STANDARD);
			output.setAnimated();
		}
		layer.setLocalTransform(transformation);
		properties.applyToLayer(layer, displayContext);
		ItemTransforms customTransforms = model.getTransforms();
		if(customTransforms!=null)
			layer.setItemTransform(customTransforms.getTransform(displayContext));
		if(model instanceof GeneralIEOBJModel<?> objModel&&objModel.isDynamic())
		{
			SpecificIEOBJModel<?> specific = objModel.getItemModel(item, holder);
			output.setAnimated();
			layer.setupSpecialModel(
					IEOBJItemRenderer.INSTANCE,
					new IEOBJItemRenderer.Argument(item.copy(), displayContext, specific, holder)
			);
		}
		else
			layer.prepareQuadList().addAll(model.getItemQuads(item, level, holder));
	}

	public record Unbaked(Identifier model) implements ItemModel.Unbaked
	{
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
				i -> i.group(Identifier.CODEC.fieldOf("model").forGetter(Unbaked::model)).apply(i, Unbaked::new)
		);

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver)
		{
			resolver.markDependency(model);
		}

		@Override
		public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation)
		{
			ModelBaker baker = context.blockModelBaker();
			ResolvedModel resolvedModel = baker.getModel(model);
			BakedIEModel baked = IEDynamicGeometry.bakeAny(resolvedModel, baker, BlockModelRotation.IDENTITY);
			ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(
					baker, resolvedModel, resolvedModel.getTopTextureSlots()
			);
			return new IEItemModel(baked, properties, transformation);
		}

		@Override
		public MapCodec<Unbaked> type()
		{
			return MAP_CODEC;
		}
	}
}
