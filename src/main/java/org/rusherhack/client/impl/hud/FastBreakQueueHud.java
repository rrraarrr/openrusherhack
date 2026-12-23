package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.module.world.FastBreak;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ShortListHudElement;
import org.rusherhack.client.api.feature.module.IModule;

public final class FastBreakQueueHud extends ShortListHudElement {
   public FastBreakQueueHud() {
      super("FastBreakQueue");
   }

   @Override
   public Component[] getComponents() {
      IModule module = RusherHackAPI.getModuleManager().getFeature("FastBreak").get();
      LinkedList list;
      if ((list = RusherHackAPI.getFieldRegistry().accessField(module, "packetMineQueue")) == null) {
         return new Component[0];
      }

      ArrayList list2 = new ArrayList();
      Iterator it = list.iterator();

      while (it.hasNext()) {
         BlockPos pos = (BlockPos)it.next();
         list2.add(Component.literal(pos.toShortString()));
      }

      return (Component[])list2.toArray(new Component[0]);
   }
}
