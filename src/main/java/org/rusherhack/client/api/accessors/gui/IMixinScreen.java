package org.rusherhack.client.api.accessors.gui;

import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screen.class)
public interface IMixinScreen {
   @Accessor("initialized")
   boolean isInitialized();

   @Invoker("addRenderableWidget")
   <T extends GuiEventListener & Renderable & NarratableEntry> T invokeAddRenderableWidget(T t);

   @Invoker("removeWidget")
   void invokeRemoveWidget(GuiEventListener guiEventListener);
}
