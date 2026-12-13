package blusunrize.lib.manual.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

/**
 * Since 1.21.2 the client no longer has a recipe manager; recipes requested via OnDatapackSyncEvent#sendRecipes are
 * cached here
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = "immersiveengineering")
public class ClientRecipeCache
{
	private static RecipeMap recipes = RecipeMap.EMPTY;
	private static int generation = 0;

	@SubscribeEvent
	public static void onRecipesReceived(RecipesReceivedEvent ev)
	{
		recipes = ev.getRecipeMap();
		++generation;
	}

	/**
	 * @return a counter that is incremented every time new recipes are received from the server
	 */
	public static int getGeneration()
	{
		return generation;
	}

	public static RecipeMap get()
	{
		return recipes;
	}

	public static ContextMap displayContext()
	{
		return SlotDisplayContext.fromLevel(Minecraft.getInstance().level);
	}

	public static ItemStack getResult(Recipe<?> recipe)
	{
		for(RecipeDisplay display : recipe.display())
		{
			ItemStack result = display.result().resolveForFirstStack(displayContext());
			if(!result.isEmpty())
				return result;
		}
		return ItemStack.EMPTY;
	}
}
