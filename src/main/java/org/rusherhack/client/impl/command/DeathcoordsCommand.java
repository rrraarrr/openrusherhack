package org.rusherhack.client.impl.command;
import java.text.DecimalFormat;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.impl.events.game.EventPlayerDeath;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class DeathcoordsCommand extends Command {
   private Vec3 vec3;
   private final DecimalFormat decimalFormat = new DecimalFormat("0.00");

   public DeathcoordsCommand() {
      super("deathcoords", "Tells you where you last died");
      String[] strings = new String[]{"death", null};
      strings[1] = "deathpos";
      this.addAliases(strings);
      RusherHackClient.eventBus.subscribe(this);
   }

   @Subscribe
   private void onPlayerDeath(EventPlayerDeath event) {
      this.vec3 = Globals.mc.player.position();
   }

   @CommandExecutor
   private String showDeathCoords() {
      if (this.vec3 == null) {
         return "No deaths found";
      }

      Object[] args = new Object[]{this.decimalFormat.format(this.vec3.x), null, null};
      args[1] = this.decimalFormat.format(this.vec3.y);
      args[2] = this.decimalFormat.format(this.vec3.z);
      return String.format("You last died at X: %s, Y: %s, Z: %s", args);
   }
}
