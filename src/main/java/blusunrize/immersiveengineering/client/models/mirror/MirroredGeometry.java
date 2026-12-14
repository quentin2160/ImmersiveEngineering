/*
 * BluSunrize
 * Copyright (c) 2022
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models.mirror;

import blusunrize.immersiveengineering.api.client.ICacheKeyProvider;
import blusunrize.immersiveengineering.client.models.BakedIEModel;
import blusunrize.immersiveengineering.client.models.CompositeBakedModel;
import blusunrize.immersiveengineering.client.models.IEDynamicGeometry;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record MirroredGeometry(UnbakedModel inner) implements IEDynamicGeometry, ResolvableModel
{
	@Override
	public void resolveDependencies(Resolver resolver)
	{
		Identifier parent = inner.parent();
		if(parent!=null)
			resolver.markDependency(parent);
		inner.resolveDependencies(resolver);
	}

	@Override
	public BakedIEModel bakeDynamic(
			TextureSlots textures, ModelBaker baker, ModelState state, ModelDebugName name, ContextMap properties,
			ItemTransforms transforms
	)
	{
		ResolvedModel resolvedInner = baker.resolveInlineModel(inner, () -> name.debugName()+"_mirrored");
		BakedIEModel baseResult = IEDynamicGeometry.bakeAny(resolvedInner, baker, new MirroredModelState(state));
		if(baseResult instanceof ICacheKeyProvider<?> cachedModel)
			return makeCached(baseResult);
		return new StaticMirroredModel(baseResult);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static BakedIEModel makeCached(BakedIEModel base)
	{
		return new CachedMirroredModel(base);
	}

	private static class StaticMirroredModel extends CompositeBakedModel<BakedIEModel>
	{
		private final List<BakedQuad> unculled;
		private final Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);

		public StaticMirroredModel(BakedIEModel base)
		{
			super(base);
			this.unculled = MirroredModelLoader.reversedQuads(base.getQuads(null, null, RandomSource.create()));
			for(Direction d : Direction.values())
				culled.put(d, MirroredModelLoader.reversedQuads(base.getQuads(null, d, RandomSource.create())));
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @Nonnull RandomSource rand, @Nonnull ModelData data)
		{
			return side==null?unculled: culled.get(side);
		}
	}
}
