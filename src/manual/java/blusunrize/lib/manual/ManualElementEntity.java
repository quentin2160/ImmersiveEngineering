/*
 * BluSunrize
 * Copyright (c) 2021
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.lib.manual;

import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import org.joml.Vector3f;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.Lazy;
import org.joml.Quaternionf;

import javax.annotation.Nullable;

public class ManualElementEntity extends SpecialManualElements
{
	private final Lazy<RenderData> renderData;

	public ManualElementEntity(ManualInstance helper, EntityType<?> entityType, @Nullable CompoundTag entityData)
	{
		super(helper);
		this.renderData = Lazy.of(() -> new RenderData(entityType, entityData));
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, ManualScreen gui, int x, int y, int mx, int my)
	{
		Entity entity = renderData.get().entity;
		int ySize = renderData.get().ySize;
		float scale = renderData.get().scale;
		float pitch = (ySize/2f)-my;
		float yaw = 60-mx;
		float xAngle = (float)Math.atan(yaw/40f);
		float yAngle = (float)Math.atan(pitch/40f);
		Quaternionf rotation = new Quaternionf().rotateZ(Mth.PI);
		Quaternionf xRotation = new Quaternionf().rotateX(yAngle*20f*Mth.DEG_TO_RAD);
		rotation.mul(xRotation);
		EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
		EntityRenderer<? super Entity, ?> renderer = dispatcher.getRenderer(entity);
		EntityRenderState state = renderer.createRenderState(entity, 1f);
		state.shadowPieces.clear();
		state.outlineColor = 0;
		if(state instanceof LivingEntityRenderState living)
		{
			living.bodyRot = 180f+xAngle*20f;
			living.yRot = xAngle*20f;
			living.xRot = -yAngle*20f;
		}
		Vector3f translation = new Vector3f(0, state.boundingBoxHeight/2f, 0);
		graphics.entity(state, scale, translation, rotation, xRotation, x, y, x+120, y+ySize);
	}

	@Override
	public boolean listForSearch(String searchTag)
	{
		return false;
	}

	@Override
	public int getPixelsTaken()
	{
		return renderData.get().ySize;
	}

	private static class RenderData
	{
		final Entity entity;
		final float entitySize;
		final float scale;
		final int ySize;

		RenderData(EntityType<?> entityType, CompoundTag entityData)
		{
			this.entity = entityType.create(Minecraft.getInstance().level, EntitySpawnReason.LOAD);
			if(entityData!=null)
				this.entity.load(TagValueInput.create(ProblemReporter.DISCARDING, Minecraft.getInstance().level.registryAccess(), entityData));
			this.entitySize = Math.max(entity.getBbWidth(), entity.getBbHeight());
			this.scale = entitySize <= 1?36: entitySize <= 3?28: 26f-entitySize;
			this.ySize = entitySize <= 2?60: 90;
		}
	}

}
