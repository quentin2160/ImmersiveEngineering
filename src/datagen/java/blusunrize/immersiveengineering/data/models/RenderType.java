package blusunrize.immersiveengineering.data.models;

/**
 * 26.1: client RenderTypes can't be used in datagen anymore; this only carries the layer name written to models
 */
public record RenderType(String name)
{
	private static final RenderType SOLID = new RenderType("solid");
	private static final RenderType CUTOUT = new RenderType("cutout");
	private static final RenderType CUTOUT_MIPPED = new RenderType("cutout_mipped");
	private static final RenderType TRANSLUCENT = new RenderType("translucent");

	public static RenderType solid()
	{
		return SOLID;
	}

	public static RenderType cutout()
	{
		return CUTOUT;
	}

	public static RenderType cutoutMipped()
	{
		return CUTOUT_MIPPED;
	}

	public static RenderType translucent()
	{
		return TRANSLUCENT;
	}
}
