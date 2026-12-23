package org.rusherhack.client.api.ui.window.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.feature.window.Window;

public class RichTextView extends ScrollableView {
   private final List<RichTextView$RichTextComponent> richTextComponentList = new ArrayList<>();
   private final Queue<RichTextView$RichTextComponent> richTextComponentQueue = new ConcurrentLinkedQueue<>();

   public RichTextView(String str, Window window) {
      super(str, window, null);
      this.setContentList(this.richTextComponentList);
   }

   public void add(Component component, int n) {
      RichTextView$RichTextComponent richTextComponent = new RichTextView$RichTextComponent(this.getWindow(), component);
      this.newComponent(richTextComponent, n);
   }

   public void newComponent(RichTextView$RichTextComponent richTextComponent, int n) {
      richTextComponent.setColor(n);
      this.richTextComponentQueue.add(richTextComponent);
   }

   @Override
   public void renderViewContent(double d, double d2) {
      RichTextView richTextView = this;
      super.renderViewContent(d, d2);

      while (!richTextView.richTextComponentQueue.isEmpty()) {
         this.richTextComponentList.add(this.richTextComponentQueue.poll());
         richTextView = this;
      }
   }

   public void add(String str, int n) {
      if (str.contains("§")) {
         this.add(Component.literal(str), n);
      } else {
         RichTextView$RichTextComponent richTextComponent = new RichTextView$RichTextComponent(this.getWindow(), str);
         this.newComponent(richTextComponent, n);
      }
   }

   @Override
   public boolean shouldAutoJumpToBottom() {
      return true;
   }

   public RichTextView(Window window) {
      super(window, null);
      this.setContentList(this.richTextComponentList);
   }

   public void clear() {
      synchronized (this.getContent()) {
         this.richTextComponentList.clear();
      }
   }
}
