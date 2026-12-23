package org.rusherhack.client.api.ui.panel;

import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.ElementBase;
import org.rusherhack.client.api.ui.ElementHandlerBase;

public abstract class PanelHandlerBase<T extends ElementBase> extends ElementHandlerBase<T> {
   public final List<T> panels = new ArrayList<>();

   public abstract T createPanel(String str);

   @Override
   public List<T> getElements() {
      return this.panels;
   }

   public void addPanel(T t) {
      this.panels.add((T)t);
   }

   public PanelHandlerBase(boolean flag) {
      super(flag);
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return RusherHackAPI.fonts().getClickGuiFontRenderer();
   }

   @Override
   public void moveElementToTop(T t) {
      this.panels.remove(t);
      this.panels.add((T)t);
   }
}
