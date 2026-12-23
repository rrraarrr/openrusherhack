package org.rusherhack.client.impl.events.game.render;

import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderOverlay extends EventCancellable {
   private final RenderOverlayType renderOverlayType;

   public EventRenderOverlay(RenderOverlayType renderOverlayType2) {
      this.renderOverlayType = renderOverlayType2;
   }

   public RenderOverlayType getRenderOverlayType() {
      return this.renderOverlayType;
   }
}
