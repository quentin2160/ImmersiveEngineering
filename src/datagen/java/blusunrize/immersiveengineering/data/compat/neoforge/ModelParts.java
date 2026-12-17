/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.data.compat.neoforge;

import com.google.gson.JsonObject;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Locale;
import java.util.Map;

/**
 * Plain data holders replacing the (moved/changed) vanilla model element classes, only used to serialize model JSON.
 */
public final class ModelParts
{
	private ModelParts()
	{
	}

	enum GuiLight
	{
		FRONT, SIDE;

		String getSerializedName()
		{
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * NeoForge per-face/element data in the old (1.21.1) shape; serialized to 26.1's format
	 */
	record ExtraFaceData(int color, int blockLight, int skyLight, boolean ambientOcclusion)
	{
		static final ExtraFaceData DEFAULT = new ExtraFaceData(0xFFFFFFFF, 0, 0, true);

		JsonObject toJson()
		{
			JsonObject obj = new JsonObject();
			if(color!=0xFFFFFFFF)
				obj.addProperty("color", Integer.toHexString(color));
			int emission = Math.max(blockLight, skyLight);
			if(emission!=0)
				obj.addProperty("light_emission", emission);
			if(!ambientOcclusion)
				obj.addProperty("ambient_occlusion", false);
			return obj;
		}
	}

	record BlockFaceUV(float[] uvs, int rotation)
	{
	}

	record BlockElementFace(
			@Nullable Direction cullForDirection, int tintIndex, String texture, BlockFaceUV uv, ExtraFaceData faceData,
			MutableObject<?> parent
	)
	{
	}

	record BlockElementRotation(Vector3f origin, Axis axis, float angle, boolean rescale)
	{
	}

	static final class BlockElement
	{
		final Vector3f from, to;
		final Map<Direction, BlockElementFace> faces;
		@Nullable
		final BlockElementRotation rotation;
		final boolean shade;
		private final ExtraFaceData faceData;

		BlockElement(Vector3f from, Vector3f to, Map<Direction, BlockElementFace> faces, @Nullable BlockElementRotation rotation, boolean shade, ExtraFaceData faceData)
		{
			this.from = from;
			this.to = to;
			this.faces = faces;
			this.rotation = rotation;
			this.shade = shade;
			this.faceData = faceData;
		}

		ExtraFaceData getFaceData()
		{
			return faceData;
		}

		/**
		 * Default UVs of a face, as computed by vanilla when "uv" is omitted
		 */
		float[] uvsByFace(Direction face)
		{
			return switch(face)
			{
				case DOWN -> new float[]{from.x(), 16.0F-to.z(), to.x(), 16.0F-from.z()};
				case UP -> new float[]{from.x(), from.z(), to.x(), to.z()};
				case NORTH -> new float[]{16.0F-to.x(), 16.0F-to.y(), 16.0F-from.x(), 16.0F-from.y()};
				case SOUTH -> new float[]{from.x(), 16.0F-to.y(), to.x(), 16.0F-from.y()};
				case WEST -> new float[]{from.z(), 16.0F-to.y(), to.z(), 16.0F-from.y()};
				case EAST -> new float[]{16.0F-to.z(), 16.0F-to.y(), 16.0F-from.z(), 16.0F-from.y()};
			};
		}
	}

	public record ItemTransform(Vector3f rotation, Vector3f translation, Vector3f scale, Vector3f rightRotation)
	{
		static final ItemTransform NO_TRANSFORM = new ItemTransform(new Vector3f(), new Vector3f(), new Vector3f(1, 1, 1), new Vector3f());

		public static final class Deserializer
		{
			public static final Vector3f DEFAULT_ROTATION = new Vector3f(0.0F, 0.0F, 0.0F);
			public static final Vector3f DEFAULT_TRANSLATION = new Vector3f(0.0F, 0.0F, 0.0F);
			public static final Vector3f DEFAULT_SCALE = new Vector3f(1.0F, 1.0F, 1.0F);
		}
	}
}
