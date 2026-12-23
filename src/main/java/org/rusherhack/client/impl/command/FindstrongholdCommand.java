package org.rusherhack.client.impl.command;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.exceptions.ValidationException;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.utils.MathUtils;

public final class FindstrongholdCommand extends Command {
   private Vec3 vec3;
   private Vec3 vec32;
   private Vec3 firstEnd;
   private Vec3 vec33;

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      Entity entity;
      if ((entity = remove.getEntity()) instanceof EyeOfEnder) {
         EyeOfEnder eyeOfEnder = (EyeOfEnder)entity;
         if (this.firstEnd == null) {
            this.firstEnd = new Vec3(eyeOfEnder.getX(), eyeOfEnder.getY(), eyeOfEnder.getZ());
            ChatUtils.print("First eye of ender set, please go further away and throw another one.");
            return;
         }

         if (this.vec33 == null) {
            this.vec33 = new Vec3(eyeOfEnder.getX(), eyeOfEnder.getY(), eyeOfEnder.getZ());
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      long l2;
      label28: {
         l2 = 17872316323508L;
         if (this.vec3 != null && this.firstEnd != null && this.vec32 != null && this.vec33 != null) {
            double[] doubles = new double[]{this.vec32.x, 0.0, 0.0, 0.0};
            doubles[1] = this.vec32.z;
            doubles[2] = this.vec33.x;
            doubles[3] = this.vec33.z;
            double[] doubles2 = doubles;
            doubles = new double[]{this.vec3.x, 0.0, 0.0, 0.0};
            doubles[1] = this.vec3.z;
            doubles[2] = this.firstEnd.x;
            doubles[3] = this.firstEnd.z;
            double[] doubles3 = doubles;
            double[] doubles4;
            if (Double.isNaN((doubles4 = MathUtils.calculateIntersection(doubles2, doubles3))[0])) {
               break label28;
            }

            if (Double.isNaN(doubles4[1]) || Double.isInfinite(doubles4[0])) {
               break label28;
            }

            if (Double.isInfinite(doubles4[1])) {
               break label28;
            }

            this.firstEnd = this.vec3 = null;
            this.vec32 = null;
            this.vec33 = null;
            RusherHackClient.eventBus.unsubscribe(this);
            long l3 = 1552598340183432616L ^ l2;
            Object[] args = new Object[]{(int)doubles4[0], null};
            args[1] = (int)doubles4[1];
            ChatUtils.print("Stronghold located at " + String.format("X: %s Z: %s", args));
         }

         return;
      }

      RusherHackClient.eventBus.unsubscribe(this);
      long l4 = 7456333213637205059L ^ l2;
      ChatUtils.print("Please try again.");
   }

   public FindstrongholdCommand() {
      super("findstronghold", "Triangulate where the coords to a stronghold can be");
      String[] strings = new String[]{"triangulate", null, null};
      strings[1] = "stronghold";
      strings[2] = "endportal";
      this.addAliases(strings);
   }

   @CommandExecutor
   private String findStronghold() {
      long l2 = 128971741184046L;
      if (Globals.mc.level != null && Globals.mc.player != null) {
         this.firstEnd = this.vec3 = null;
         this.vec32 = null;
         this.vec33 = null;
         RusherHackClient.eventBus.subscribe(this);
         long l3 = 3092824312536210767L ^ l2;
         return "Throw an Eye of Ender to start searching for a stronghold";
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      Entity entity;
      if ((entity = add.getEntity()) instanceof EyeOfEnder) {
         EyeOfEnder eyeOfEnder = (EyeOfEnder)entity;
         if (this.vec3 == null) {
            this.vec3 = new Vec3(eyeOfEnder.getX(), eyeOfEnder.getY(), eyeOfEnder.getZ());
            return;
         }

         if (this.vec32 == null) {
            this.vec32 = new Vec3(eyeOfEnder.getX(), eyeOfEnder.getY(), eyeOfEnder.getZ());
            ChatUtils.print("Please wait...");
         }
      }
   }
}
