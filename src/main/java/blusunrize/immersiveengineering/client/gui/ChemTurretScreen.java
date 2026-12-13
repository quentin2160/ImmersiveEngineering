/*
 * BluSunrize
 * Copyright (c) 2019
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.gui;

import net.minecraft.client.renderer.RenderPipelines;
import blusunrize.immersiveengineering.api.Lib;
import blusunrize.immersiveengineering.client.gui.elements.GuiButtonBoolean;
import blusunrize.immersiveengineering.client.gui.elements.GuiButtonIE.ButtonTexture;
import blusunrize.immersiveengineering.client.gui.info.FluidInfoArea;
import blusunrize.immersiveengineering.client.gui.info.InfoArea;
import blusunrize.immersiveengineering.client.gui.info.TooltipArea;
import blusunrize.immersiveengineering.common.gui.TurretMenu.ChemTurretMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

import static blusunrize.immersiveengineering.api.IEApi.ieLoc;

public class ChemTurretScreen extends TurretScreen<ChemTurretMenu>
{
	private static final Identifier TANK_BACKGROUND = ieLoc("turret/tank_background");
	private static final Identifier TANK_OVERLAY = ieLoc("turret/tank_overlay");
	private static final ButtonTexture NO_BURN = new ButtonTexture(ieLoc("turret/no_burn"));
	private static final ButtonTexture BURN = new ButtonTexture(ieLoc("turret/burn"));

	public ChemTurretScreen(ChemTurretMenu container, Inventory inventoryPlayer, Component title)
	{
		super(container, inventoryPlayer, title);
	}

	@Nonnull
	@Override
	protected List<InfoArea> makeInfoAreas()
	{
		List<InfoArea> areas = new ArrayList<>(super.makeInfoAreas());
		areas.add(new FluidInfoArea(
				menu.tank, new Rect2i(leftPos+134, topPos+16, 16, 47), 20, 51, TANK_OVERLAY
		));
		areas.add(new TooltipArea(
				new Rect2i(leftPos+135, topPos+68, 14, 14),
				Component.translatable(Lib.GUI_CONFIG+"turret.ignite_fluid")
		));
		return areas;
	}

	@Override
	protected void drawContainerBackgroundPre(@Nonnull GuiGraphicsExtractor graphics, float f, int mx, int my)
	{
		super.drawContainerBackgroundPre(graphics, f, mx, my);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos+132, topPos+14, 176, 0, 20, 51, 256, 256);
	}

	@Override
	protected void addCustomButtons()
	{
		this.addRenderableWidget(new GuiButtonBoolean(
				leftPos+135, topPos+68, 14, 14, Component.empty(), menu.ignite, NO_BURN, BURN,
				btn -> {
					CompoundTag tag = new CompoundTag();
					int listOffset = -1;
					tag.putBoolean("ignite", btn.getNextState());
					handleButtonClick(tag, listOffset);
				}
		));
	}
}
