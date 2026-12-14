/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client;

import net.minecraft.data.AtlasIds;
import com.mojang.math.Quadrant;
import blusunrize.immersiveengineering.api.utils.Color4;
import blusunrize.immersiveengineering.common.util.sound.IEBlockEntitySound;
import blusunrize.immersiveengineering.mixin.accessors.client.FontResourceManagerAccess;
import blusunrize.immersiveengineering.mixin.accessors.client.MinecraftAccess;
import com.google.common.base.Preconditions;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.compress.utils.IOUtils;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class ClientUtils
{
	public static Minecraft mc()
	{
		return Minecraft.getInstance();
	}

	public static TextureAtlasSprite getSprite(Identifier rl)
	{
		return mc().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(rl);
	}

	public static Font font()
	{
		return mc().font;
	}

	public static float partialTicks()
	{
		return mc().getDeltaTracker().getGameTimeDeltaTicks();
	}

	public static BufferedImage readBufferedImage(InputStream imageStream) throws IOException
	{
		BufferedImage bufferedimage;

		try
		{
			bufferedimage = ImageIO.read(imageStream);
		} finally
		{
			IOUtils.closeQuietly(imageStream);
		}

		return bufferedimage;
	}

	public static Font unicodeFontRender()
	{
		// 26.1: TODO restore a uniform font renderer (fonts are now selected via FontDescription in the text style)
		return font();
	}

	public static int getDarkenedTextColour(int colour)
	{
		int r = (colour >> 16&255)/4;
		int g = (colour >> 8&255)/4;
		int b = (colour&255)/4;
		return r<<16|g<<8|b;
	}

	public static IEBlockEntitySound generatePositionedIESound(SoundEvent soundEvent, float volume, float pitch, BlockPos pos)
	{
		IEBlockEntitySound sound = new IEBlockEntitySound(soundEvent, volume, pitch, pos);
		sound.evaluateVolume();
		ClientUtils.mc().getSoundManager().play(sound);
		return sound;
	}

	public static Quaternionf degreeToQuaterion(double x, double y, double z)
	{
		x = Math.toRadians(x);
		y = Math.toRadians(y);
		z = Math.toRadians(z);
		Quaternionf qYaw = new Quaternionf(0, (float)Math.sin(y/2), 0, (float)Math.cos(y/2));
		Quaternionf qPitch = new Quaternionf((float)Math.sin(x/2), 0, 0, (float)Math.cos(x/2));
		Quaternionf qRoll = new Quaternionf(0, 0, (float)Math.sin(z/2), (float)Math.cos(z/2));

		qYaw.mul(qRoll);
		qYaw.mul(qPitch);
		return qYaw;
	}

	public static Vec3[] applyMatrixToVertices(Transformation matrix, Vec3... vertices)
	{
		if(matrix==null)
			return vertices;
		Vec3[] ret = new Vec3[vertices.length];
		for(int i = 0; i < ret.length; i++)
		{
			Vector4f vec = new Vector4f((float)vertices[i].x, (float)vertices[i].y, (float)vertices[i].z, 1);
			matrix.transformPosition(vec);
			vec.mul(1 / vec.w);
			ret[i] = new Vec3(vec.x(), vec.y(), vec.z());
		}
		return ret;
	}

	public static Color4 pulseRGBAlpha(Color4 rgba, int tickrate, float min, float max)
	{
		float f_alpha = mc().player.tickCount%(tickrate*2)/(float)tickrate;
		if(f_alpha > 1)
			f_alpha = 2-f_alpha;
		return new Color4(rgba.r(), rgba.g(), rgba.b(), Mth.clamp(f_alpha, min, max));
	}

	public static int findTextureOffset(VertexFormat vf)
	{
		return findOffset(vf, VertexFormatElement.UV0);
	}

	public static int findPositionOffset(VertexFormat vf)
	{
		return findOffset(vf, VertexFormatElement.POSITION);
	}

	private static int findOffset(VertexFormat vf, VertexFormatElement element)
	{
		int offset = vf.getOffset(element);
		Preconditions.checkState(offset >= 0&&offset%4==0);
		return offset/4;
	}

	public static Transformation rotateTo(Direction d)
	{
		return new Transformation(null)
				.blockCornerToCenter()
				.compose(toModelRotation(d).transformation())
				.blockCenterToCorner();
	}

	public static BlockModelRotation toModelRotation(Direction d)
	{
		return BlockModelRotation.get(switch(d)
		{
			case DOWN -> Quadrant.fromXYAngles(Quadrant.R90, Quadrant.R0);
			case UP -> Quadrant.fromXYAngles(Quadrant.R270, Quadrant.R0);
			case NORTH -> Quadrant.fromXYAngles(Quadrant.R0, Quadrant.R0);
			case SOUTH -> Quadrant.fromXYAngles(Quadrant.R0, Quadrant.R180);
			case WEST -> Quadrant.fromXYAngles(Quadrant.R0, Quadrant.R270);
			case EAST -> Quadrant.fromXYAngles(Quadrant.R0, Quadrant.R90);
		});
	}
}
