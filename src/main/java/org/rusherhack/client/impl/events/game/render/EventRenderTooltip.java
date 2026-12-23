package org.rusherhack.client.impl.events.game.render;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import org.joml.Matrix3x2fStack;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderTooltip extends EventCancellable {
   private final int mouseX;
   private final ClientTooltipPositioner clientTooltipPositioner;
   private final int mouseY;
   private final GuiGraphics guiGraphics;
   private final List<ClientTooltipComponent> clientTooltipComponentList;

   public int getMouseX() {
      return this.mouseX;
   }

   public EventRenderTooltip(GuiGraphics graphics, List<ClientTooltipComponent> list, int n, int n2, ClientTooltipPositioner clientTooltipPositioner2) {
      this.guiGraphics = graphics;
      this.clientTooltipComponentList = list;
      this.mouseX = n;
      this.mouseY = n2;
      this.clientTooltipPositioner = clientTooltipPositioner2;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public Matrix3x2fStack getPose() {
      return this.guiGraphics.pose();
   }

   public int getMouseY() {
      return this.mouseY;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }

   public ClientTooltipPositioner getClientTooltipPositioner() {
      return this.clientTooltipPositioner;
   }

   public List<ClientTooltipComponent> getClientTooltipComponentList() {
      return this.clientTooltipComponentList;
   }
}
