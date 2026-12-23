package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.RichPresence;

import org.rusherhack.client.api.utils.objects.Dimension;

public final class RichPresenceSmallImageField extends RichPresenceFieldBase {
   public RichPresenceSmallImageField(RichPresence richPresence, String str) {
      super(str);
   }

   @Override
   public String getValue() {
      Dimension dimension;
      return (dimension = Dimension.getLoaded()) == null ? "Unknown" : dimension.getDisplayName();
   }
}
