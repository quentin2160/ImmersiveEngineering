/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.gui;

import net.minecraft.util.ARGB;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;

import blusunrize.immersiveengineering.api.Lib;
import blusunrize.immersiveengineering.common.gui.CrateEntityContainer;
import blusunrize.immersiveengineering.common.gui.CrateMenu;
import blusunrize.immersiveengineering.common.network.MessageContainerUpdate;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nonnull;
import java.util.Objects;

public abstract class CrateScreen<C extends CrateMenu> extends IEContainerScreen<C>
{
	private EditBox nameField;

	public CrateScreen(C container, Inventory inventoryPlayer, Component title)
	{
		super(container, inventoryPlayer, title, makeTextureLocation("crate"), 176, 168);
	}

	@Override
	protected void init()
	{
		super.init();
		this.nameField = new EditBox(this.font, leftPos+titleLabelX, topPos+titleLabelY, 162, 12, Component.translatable("container.repair"));
		this.nameField.setTextColor(Lib.COLOUR_I_ImmersiveOrange);
		this.nameField.setBordered(false);
		this.nameField.setMaxLength(30);
		this.nameField.setResponder(s -> {
			if(!Objects.equals(s, this.title.getString()))
			{
				CompoundTag message = new CompoundTag();
				message.putString("name", s);
				ClientPacketDistributor.sendToServer(new MessageContainerUpdate(getMenu().containerId, message));
			}
		});
		this.nameField.setValue(this.title.getString());
		this.addWidget(this.nameField);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float partial)
	{
		super.extractRenderState(graphics, mx, my, partial);
		this.nameField.extractRenderState(graphics, mx, my, partial);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
	{
		graphics.text(this.font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, ARGB.opaque(Lib.COLOUR_I_ImmersiveOrange), true);
	}

	@Override
	public boolean keyPressed(KeyEvent event)
	{
			int key = event.key();
			int scancode = event.scancode();
			int p_keyPressed_3_ = event.modifiers();
		if(this.nameField.isFocused()&&key!=GLFW.GLFW_KEY_ESCAPE)
			if(this.nameField.keyPressed(event)||this.nameField.canConsumeInput())
				return true;
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
			double mouseX = event.x();
			double mouseY = event.y();
			int mouseButton = event.button();
		boolean ret = super.mouseClicked(new MouseButtonEvent(mouseX, mouseY, event.buttonInfo()), doubleClick);
		if(this.nameField.mouseClicked(new MouseButtonEvent(mouseX, mouseY, event.buttonInfo()), doubleClick))
		{
			this.nameField.setFocused(true);
			ret = true;
		}
		else if(this.nameField.isFocused())
		{
			this.nameField.setFocused(false);
			ret = true;
		}
		return ret;
	}


	// Unfortunately necessary to calm down the compiler wrt generics
	public static class StandardCrate extends CrateScreen<CrateMenu>
	{
		public StandardCrate(CrateMenu container, Inventory inventoryPlayer, Component title)
		{
			super(container, inventoryPlayer, title);
		}
	}

	public static class EntityCrate extends CrateScreen<CrateEntityContainer>
	{
		public EntityCrate(CrateEntityContainer container, Inventory inventoryPlayer, Component title)
		{
			super(container, inventoryPlayer, title);
		}
	}
}