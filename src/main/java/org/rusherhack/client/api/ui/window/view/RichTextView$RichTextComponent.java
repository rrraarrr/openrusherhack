package org.rusherhack.client.api.ui.window.view;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.component.ParagraphComponent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.utils.ChatUtils;

public final class RichTextView$RichTextComponent extends ParagraphComponent {
   private final Component component;

   public RichTextView$RichTextComponent(Window window, Component component2) {
      super(window, ChatUtils.stripFormatting(component2.getString()));
      this.component = component2;
   }

   @Nullable
   @Override
   public List<ContextAction> getContextMenu() {
      ArrayList list = new ArrayList();
      list.add(new ContextAction("Copy", () -> Globals.mc.keyboardHandler.setClipboard(this.getText())));
      return list;
   }

   public RichTextView$RichTextComponent(Window window, String str) {
      super(window, str);
      this.component = null;
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
      if (this.component != null) {
         super.parent = windowView;
         super.heightCache = this.getFontRenderer().drawWrappedText(this.component, super.x, super.y, super.color, super.parent.getViewWidth(), super.lineSpacing);
      } else {
         super.renderContent(d, d2, windowView);
      }
   }
}
