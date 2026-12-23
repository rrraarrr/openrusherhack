package org.rusherhack.client.impl.command;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import net.minecraft.world.entity.Entity;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.exceptions.ValidationException;

public final class HclipCommand extends Command {
   public HclipCommand() {
      super("hclip", "Teleport horizontally");
      String[] strings = new String[]{"horizontaltp", null, null};
      strings[1] = "horizontalclip";
      strings[2] = "horizontal";
      this.addAliases(strings);
   }

   @CommandExecutor
   @CommandExecutor$Argument("distance")
   public String hclip(double d) {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         boolean flag = Globals.mc.player.getVehicle() != null;

         boolean flag2 = (boolean)flag;
         Entity entity = flag2 ? Globals.mc.player.getVehicle() : Globals.mc.player;
         int n = flag2 ? 20 : 10;
         int n2 = (int)Math.ceil(Math.abs(d / n));
         int n3;
         int n4 = n3 = 0;

         while (true) {
            if (n4 >= n2 - 1) {
               double d2 = Math.toRadians(-Globals.mc.player.getYRot());
               entity.setPos(entity.getX() + Math.sin(d2) * d, entity.getY(), entity.getZ() + Math.cos(d2) * d);
               if (flag2) {
                  Globals.mc.player.connection.send(new ServerboundMoveVehiclePacket(entity.position(), entity.getYRot(), entity.getXRot(), entity.onGround()));
               } else {
                  ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                  double x = entity.getX();
                  double y = entity.getY();
                  double z = entity.getZ();
                  clientPacketListener.send(new Pos(x, y, z, true, Globals.mc.player.horizontalCollision));
               }

               return String.format("Teleported you %s blocks", new Object[]{d});
            }

            if (flag2) {
               Globals.mc.player.connection.send(new ServerboundMoveVehiclePacket(entity.position(), entity.getYRot(), entity.getXRot(), entity.onGround()));
            } else {
               Globals.mc.player.connection.send(new StatusOnly(true, Globals.mc.player.horizontalCollision));
            }

            n4 = ++n3;
         }
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }
}
