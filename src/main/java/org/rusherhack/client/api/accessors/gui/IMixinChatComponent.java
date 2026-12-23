package org.rusherhack.client.api.accessors.gui;

import java.util.List;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ChatComponent.class)
public interface IMixinChatComponent {
   @Accessor("trimmedMessages")
   List<Line> getTrimmedMessages();

   @Accessor("allMessages")
   List<GuiMessage> getAllMessages();

   @Accessor("chatScrollbarPos")
   int getChatScrollbarPos();

   @Invoker("refreshTrimmedMessages")
   void invokeRefreshTrimmedMessage();
}
