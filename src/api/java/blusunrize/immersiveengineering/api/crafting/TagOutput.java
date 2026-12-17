/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.crafting;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.utils.codec.IECodecs;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.util.Pair;
import org.jetbrains.annotations.Nullable;
import java.util.Objects;
import net.minecraft.world.item.ItemStackTemplate;
import malte0811.dualcodecs.DualCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.function.Function;

public class TagOutput
{
	public static final TagOutput EMPTY = new TagOutput(ItemStack.EMPTY);
	// 26.1: item components are bound after recipes are parsed, so stacks are stored as templates and created lazily
	// Tags in outputs may refer to tags that don't exist (e.g. optional secondary outputs), so they are resolved lazily
	private static final Codec<TagKey<Item>> HASH_TAG = Codec.STRING.comapFlatMap(
			s -> s.startsWith("#")?
					Identifier.read(s.substring(1)).map(id -> TagKey.create(Registries.ITEM, id)):
					DataResult.error(() -> "Not a tag: "+s),
			tag -> "#"+tag.location()
	);
	private static final Codec<Pair<TagKey<Item>, Integer>> LAZY_TAG = Codec.either(
			RecordCodecBuilder.<Pair<TagKey<Item>, Integer>>create(inst -> inst.group(
					HASH_TAG.fieldOf("basePredicate").forGetter(Pair::getFirst),
					Codec.INT.fieldOf("count").forGetter(Pair::getSecond)
			).apply(inst, Pair::of)),
			HASH_TAG.xmap(t -> Pair.of(t, 1), Pair::getFirst)
	).xmap(
			e -> e.map(java.util.function.Function.identity(), java.util.function.Function.identity()),
			p -> p.getSecond()==1?Either.right(p): Either.left(p)
	);
	public static final DualCodec<RegistryFriendlyByteBuf, TagOutput> CODECS = new DualCodec<>(
			Codec.either(LAZY_TAG, Codec.either(IngredientWithSize.CODEC, ItemStackTemplate.CODEC)).xmap(
					e -> e.map(
							p -> new TagOutput(p.getFirst(), p.getSecond()),
							e2 -> e2.map(TagOutput::new, TagOutput::new)
					),
					out -> {
						if(out.tag!=null)
							return Either.left(Pair.of(out.tag, out.tagCount));
						else if(out.ingredient!=null)
							return Either.right(Either.left(out.ingredient));
						else
							return Either.right(Either.right(Objects.requireNonNull(out.template)));
					}
			),
			ItemStack.OPTIONAL_STREAM_CODEC.map(TagOutput::new, TagOutput::get)
	);

	@Nullable
	private final IngredientWithSize ingredient;
	@Nullable
	private final ItemStackTemplate template;
	@Nullable
	private TagKey<Item> tag;
	private int tagCount;
	private ItemStack cachedStack;

	private TagOutput(@Nullable IngredientWithSize ingredient, @Nullable ItemStackTemplate template)
	{
		this.ingredient = ingredient;
		this.template = template;
		if(ingredient==null&&template==null)
			cachedStack = ItemStack.EMPTY;
	}

	public TagOutput(ItemStackTemplate template)
	{
		this(null, template);
	}

	public TagOutput(ItemLike type)
	{
		this(type, 1);
	}

	public TagOutput(ItemLike type, int count)
	{
		this(null, new ItemStackTemplate(type.asItem(), count));
	}

	public TagOutput(IngredientWithSize type)
	{
		this(type, null);
	}

	public TagOutput(ItemStack stack)
	{
		this(null, stack.isEmpty()?null: ItemStackTemplate.fromNonEmptyStack(stack));
	}

	public TagOutput(TagKey<Item> type, int count)
	{
		this(null, null);
		this.cachedStack = null;
		this.tag = type;
		this.tagCount = count;
	}

	public TagOutput(TagKey<Item> type)
	{
		this(type, 1);
	}

	public ItemStack get()
	{
		if(cachedStack==null)
		{
			if(tag!=null)
			{
				List<ItemStack> stacks = BuiltInRegistries.ITEM.get(tag)
						.map(set -> set.stream().map(h -> new ItemStack(h, tagCount)).toList())
						.orElse(List.of());
				cachedStack = stacks.isEmpty()?ItemStack.EMPTY: IEApi.getPreferredStackbyMod(stacks.toArray(ItemStack[]::new));
			}
			else if(ingredient!=null)
				cachedStack = ingredient.basePredicate.isEmpty()?ItemStack.EMPTY: IEApi.getPreferredStackbyMod(ingredient.getMatchingStacks());
			else
				cachedStack = Objects.requireNonNull(template).create();
		}
		return cachedStack;
	}
}
