/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models.split;

import blusunrize.immersiveengineering.client.models.BakedIEModel;
import blusunrize.immersiveengineering.client.models.IEDynamicGeometry;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UnbakedSplitModel implements IEDynamicGeometry, ResolvableModel
{
	private final UnbakedModel baseModel;
	private final Set<Vec3i> parts;
	private final boolean dynamic;
	@Nonnull
	private final Vec3i size;

	public UnbakedSplitModel(UnbakedModel baseModel, List<Vec3i> parts, boolean dynamic, @NotNull Vec3i size)
	{
		this.baseModel = baseModel;
		this.parts = new HashSet<>(parts);
		this.dynamic = dynamic;
		this.size = size;
	}

	@Override
	public void resolveDependencies(Resolver resolver)
	{
		Identifier parent = baseModel.parent();
		if(parent!=null)
			resolver.markDependency(parent);
		baseModel.resolveDependencies(resolver);
	}

	@Override
	public BakedIEModel bakeDynamic(
			TextureSlots textures, ModelBaker baker, ModelState modelTransform, ModelDebugName name,
			ContextMap properties, ItemTransforms transforms
	)
	{
		ResolvedModel inner = baker.resolveInlineModel(baseModel, () -> name.debugName()+"_inner");
		BakedIEModel bakedBase = IEDynamicGeometry.bakeAny(inner, baker, BlockModelRotation.IDENTITY);
		if(dynamic)
			return makeDynamic(bakedBase, modelTransform);
		else
			return new BakedBasicSplitModel(bakedBase, parts, modelTransform, size, transforms);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private BakedIEModel makeDynamic(BakedIEModel bakedBase, ModelState modelTransform)
	{
		return new BakedDynamicSplitModel(bakedBase, parts, modelTransform, size);
	}
}
