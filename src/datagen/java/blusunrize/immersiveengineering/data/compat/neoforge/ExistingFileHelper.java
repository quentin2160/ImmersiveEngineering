/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.data.compat.neoforge;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Minimal replacement for NeoForge's removed ExistingFileHelper: looks up resources in the given resource directories
 * and on the classpath (vanilla and IE resources), and tracks generated files.
 */
public class ExistingFileHelper
{
	public interface IResourceType
	{
		PackType getPackType();

		String getSuffix();

		String getPrefix();
	}

	public static class ResourceType implements IResourceType
	{
		final PackType packType;
		final String suffix, prefix;

		public ResourceType(PackType type, String suffix, String prefix)
		{
			this.packType = type;
			this.suffix = suffix;
			this.prefix = prefix;
		}

		@Override
		public PackType getPackType()
		{
			return packType;
		}

		@Override
		public String getSuffix()
		{
			return suffix;
		}

		@Override
		public String getPrefix()
		{
			return prefix;
		}
	}

	private final List<Path> roots;
	private final Set<String> generated = new HashSet<>();

	public ExistingFileHelper(List<Path> roots)
	{
		this.roots = new ArrayList<>(roots);
	}

	private static String path(Identifier loc, PackType packType, String pathSuffix, String pathPrefix)
	{
		String prefix = pathPrefix.isEmpty()?"": pathPrefix+"/";
		return packType.getDirectory()+"/"+loc.getNamespace()+"/"+prefix+loc.getPath()+pathSuffix;
	}

	private Resource find(String path)
	{
		for(Path root : roots)
		{
			Path file = root.resolve(path);
			if(Files.isRegularFile(file))
				return new Resource(null, () -> Files.newInputStream(file));
		}
		URL url = ExistingFileHelper.class.getClassLoader().getResource(path);
		if(url!=null)
			return new Resource(null, url::openStream);
		return null;
	}

	public boolean exists(Identifier loc, PackType packType)
	{
		return exists(loc, packType, "", "");
	}

	public boolean exists(Identifier loc, IResourceType type)
	{
		return exists(loc, type.getPackType(), type.getSuffix(), type.getPrefix());
	}

	public boolean exists(Identifier loc, PackType packType, String pathSuffix, String pathPrefix)
	{
		String path = path(loc, packType, pathSuffix, pathPrefix);
		return generated.contains(path)||find(path)!=null;
	}

	public void trackGenerated(Identifier loc, IResourceType type)
	{
		trackGenerated(loc, type.getPackType(), type.getSuffix(), type.getPrefix());
	}

	public void trackGenerated(Identifier loc, PackType packType, String pathSuffix, String pathPrefix)
	{
		generated.add(path(loc, packType, pathSuffix, pathPrefix));
	}

	public Resource getResource(Identifier loc, PackType packType, String pathSuffix, String pathPrefix) throws FileNotFoundException
	{
		String path = path(loc, packType, pathSuffix, pathPrefix);
		Resource res = find(path);
		if(res==null)
			throw new FileNotFoundException(path);
		return res;
	}

	public Resource getResource(Identifier loc, PackType packType) throws FileNotFoundException
	{
		return getResource(loc, packType, "", "");
	}

	public boolean isEnabled()
	{
		return true;
	}
}
