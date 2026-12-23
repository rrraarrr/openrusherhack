package org.rusherhack.client.impl.command.arg;
import org.rusherhack.client.impl.manager.ServerState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.arg.PlayerReference;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class PlayerReferenceArg implements IArg<PlayerReference> {
   public PlayerReference parsePlayerReference(CommandProcessingSink sink, String str) {
      PlayerInfo playerInfo = null;
      if (Globals.mc.player != null) {
         Iterator it = ServerState.serverState.getOnlinePlayers().iterator();

         while (it.hasNext()) {
            PlayerInfo playerInfo2;
            if ((playerInfo2 = (PlayerInfo)it.next()).getProfile().name().equalsIgnoreCase(str)) {
               playerInfo = playerInfo2;
               break;
            }
         }
      }

      return new PlayerReference(str, playerInfo);
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      if (Globals.mc.player != null) {
         Iterator it = ServerState.serverState.getOnlinePlayers().iterator();

         while (it.hasNext()) {
            PlayerInfo playerInfo;
            if ((playerInfo = (PlayerInfo)it.next()).getProfile().name().toLowerCase().contains(str.toLowerCase())) {
               list.add(playerInfo.getProfile().name());
            }
         }
      }

      return list;
   }
   public org.rusherhack.client.api.feature.command.arg.PlayerReference parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parsePlayerReference(_a0, _a1); }
}
