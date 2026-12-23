package org.rusherhack.client.api.ui.window.view;

import java.util.Comparator;
import org.rusherhack.core.interfaces.INamed;

public final class ListView$Column<T extends org.rusherhack.client.api.ui.window.content.ListItemContent> implements INamed {
   private final String name;
   final double widthRatio;
   private Comparator<T> comparator;

   public ListView$Column(ListView listView, String str, double d) {
      this(listView, str, null, d);
      this.setComparator(Comparator.comparing(a -> a.getAsString(this)));
   }

   public ListView$Column(ListView listView, String str) {
      this(listView, str, 1.0);
   }

   public ListView$Column(ListView listView, String str, Comparator comparator2, double d) {
      this.name = str;
      this.comparator = comparator2;
      this.widthRatio = d;
   }

   public void setComparator(Comparator<T> comparator2) {
      this.comparator = comparator2;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public Comparator<T> getComparator() {
      return this.comparator;
   }
}
