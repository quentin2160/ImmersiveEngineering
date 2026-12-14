/*
 * BluSunrize
 * Copyright (c) 2022
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models.mirror;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.core.Direction;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public class MirroredModelState implements ModelState
{
	private static final Transformation MIRRORED_IDENTITY = new Transformation(
			null, null, new Vector3f(-1, 1, 1), null
	);
	private final ModelState inner;
	private final Transformation mirroredMainRotation;

	public MirroredModelState(ModelState inner)
	{
		this.inner = inner;
		this.mirroredMainRotation = inner.transformation().compose(MIRRORED_IDENTITY);
	}

	@Override
	public Transformation transformation()
	{
		return mirroredMainRotation;
	}

	@Override
	public Matrix4fc faceTransformation(Direction face)
	{
		return inner.faceTransformation(face);
	}

	@Override
	public Matrix4fc inverseFaceTransformation(Direction face)
	{
		return inner.inverseFaceTransformation(face);
	}
}
