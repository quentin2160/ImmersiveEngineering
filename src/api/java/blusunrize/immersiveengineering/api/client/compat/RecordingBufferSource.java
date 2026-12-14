/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Records vertices emitted by "immediate mode" (pre 1.21.9) rendering code and replays them into the 1.21.9+ submit
 * based pipeline. Vertices must be emitted relative to an identity PoseStack; the actual pose is applied on replay.
 */
public class RecordingBufferSource implements MultiBufferSource
{
	private final Map<RenderType, Recorder> recorders = new LinkedHashMap<>();
	private final List<SubmitTask> tasks = new ArrayList<>();

	/**
	 * Records an arbitrary submit (e.g. an item render state) that is executed on replay with the given pose
	 * (relative to the replay pose)
	 */
	public void addTask(PoseStack.Pose pose, BiConsumer<PoseStack, SubmitNodeCollector> task)
	{
		tasks.add(new SubmitTask(pose.copy(), task));
	}

	@Override
	public VertexConsumer getBuffer(RenderType renderType)
	{
		return recorders.computeIfAbsent(renderType, $ -> new Recorder());
	}

	public boolean isEmpty()
	{
		return tasks.isEmpty()&&recorders.values().stream().allMatch(r -> r.vertices.isEmpty());
	}

	public void submitTo(PoseStack poseStack, SubmitNodeCollector collector)
	{
		for(Map.Entry<RenderType, Recorder> entry : recorders.entrySet())
		{
			List<Vertex> vertices = entry.getValue().finish();
			if(vertices.isEmpty())
				continue;
			collector.submitCustomGeometry(poseStack, entry.getKey(), (pose, out) -> {
				Vector3f normal = new Vector3f();
				for(Vertex v : vertices)
				{
					out.addVertex(pose, v.x, v.y, v.z);
					out.setColor(v.color);
					out.setUv(v.u, v.v);
					out.setUv1(v.overlay&0xffff, (v.overlay >> 16)&0xffff);
					out.setUv2(v.light&0xffff, (v.light >> 16)&0xffff);
					pose.transformNormal(v.nx, v.ny, v.nz, normal);
					out.setNormal(normal.x(), normal.y(), normal.z());
					out.setLineWidth(v.lineWidth);
				}
			});
		}
		recorders.clear();
		for(SubmitTask task : tasks)
		{
			poseStack.pushPose();
			poseStack.last().pose().mul(task.pose().pose());
			poseStack.last().normal().mul(task.pose().normal());
			task.task().accept(poseStack, collector);
			poseStack.popPose();
		}
		tasks.clear();
	}

	private record SubmitTask(PoseStack.Pose pose, BiConsumer<PoseStack, SubmitNodeCollector> task)
	{
	}

	private static final class Vertex
	{
		float x, y, z;
		int color = -1;
		float u, v;
		int overlay, light;
		float nx, ny = 1, nz;
		float lineWidth = 1;
	}

	private static final class Recorder implements VertexConsumer
	{
		private final List<Vertex> vertices = new ArrayList<>();
		private Vertex current;

		List<Vertex> finish()
		{
			current = null;
			return vertices;
		}

		@Override
		public VertexConsumer addVertex(float x, float y, float z)
		{
			current = new Vertex();
			current.x = x;
			current.y = y;
			current.z = z;
			vertices.add(current);
			return this;
		}

		@Override
		public VertexConsumer setColor(int r, int g, int b, int a)
		{
			current.color = (a&255) << 24|(r&255) << 16|(g&255) << 8|(b&255);
			return this;
		}

		@Override
		public VertexConsumer setColor(int color)
		{
			current.color = color;
			return this;
		}

		@Override
		public VertexConsumer setUv(float u, float v)
		{
			current.u = u;
			current.v = v;
			return this;
		}

		@Override
		public VertexConsumer setUv1(int u, int v)
		{
			current.overlay = (u&0xffff)|(v&0xffff) << 16;
			return this;
		}

		@Override
		public VertexConsumer setUv2(int u, int v)
		{
			current.light = (u&0xffff)|(v&0xffff) << 16;
			return this;
		}

		@Override
		public VertexConsumer setNormal(float x, float y, float z)
		{
			current.nx = x;
			current.ny = y;
			current.nz = z;
			return this;
		}

		@Override
		public VertexConsumer setLineWidth(float width)
		{
			current.lineWidth = width;
			return this;
		}
	}
}
