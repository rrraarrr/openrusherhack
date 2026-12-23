package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.combat.AutoDisconnect;

import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventQuit$Reason;
import org.rusherhack.core.event.listener.EventListener;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class AutoDisconnectListener implements EventListener {
   public final AutoDisconnect autoDisconnect;

   public AutoDisconnectListener(AutoDisconnect autoDisconnect2) {
      this.autoDisconnect = autoDisconnect2;
   }

   @Subscribe(stage = Stage.PRE)
   private void onQuit(EventQuit event) {
      if (event.getReason() == EventQuit$Reason.DISCONNECT && !Globals.mc.isLocalServer()) {
         this.autoDisconnect.sendIllegalDisconnect();
      }
   }

   @Override
   public boolean isListening() {
      if (!(Boolean)this.autoDisconnect.illegalDisconnect.getValue() || !this.autoDisconnect.isToggled() && !(Boolean)this.autoDisconnect.alwaysOn.getValue()) {
         return false;
      }

      return true;
   }
}
