package org.rusherhack.client.impl.baritone;

import baritone.api.process.IBaritoneProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;

public final class BaritoneCustomProcess implements IBaritoneProcess {
   public static boolean active = false;

   @Override
   public boolean isTemporary() {
      return true;
   }

   @Override
   public boolean isActive() {
      return active;
   }

   @Override
   public void onLostControl() {
   }

   @Override
   public String displayName0() {
      return "RUSHERHACK PAUSE PROCESS";
   }

   @Override
   public PathingCommand onTick(boolean flag, boolean flag2) {
      return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
   }

   @Override
   public double priority() {
      return 69.0;
   }
}
