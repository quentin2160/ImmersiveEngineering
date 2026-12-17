/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.data.models;

import blusunrize.immersiveengineering.client.models.ModelConfigurableSides.Loader;
import blusunrize.immersiveengineering.client.models.ModelConfigurableSides.Type;
import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;
import blusunrize.immersiveengineering.data.compat.neoforge.CustomLoaderBuilder;
import blusunrize.immersiveengineering.data.compat.neoforge.ModelBuilder;
import blusunrize.immersiveengineering.data.compat.neoforge.ExistingFileHelper;

public class SideConfigBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T>
{
	public static <T extends ModelBuilder<T>>
	SideConfigBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper)
	{
		return new SideConfigBuilder<>(parent, existingFileHelper);
	}

	protected SideConfigBuilder(T parent, ExistingFileHelper existingFileHelper)
	{
		super(Loader.NAME, parent, existingFileHelper, false);
	}

	private Type type;
	private Identifier baseName;

	public SideConfigBuilder<T> type(Type type)
	{
		Preconditions.checkNotNull(type);
		Preconditions.checkState(this.type==null);
		this.type = type;
		return this;
	}

	public SideConfigBuilder<T> baseName(Identifier baseName)
	{
		Preconditions.checkNotNull(baseName);
		Preconditions.checkState(this.baseName==null);
		this.baseName = baseName;
		return this;
	}

	@Override
	public JsonObject toJson(JsonObject json)
	{
		json = super.toJson(json);
		json.addProperty("type", type.getName());
		json.addProperty("base_name", baseName.toString());
		return json;
	}
}
