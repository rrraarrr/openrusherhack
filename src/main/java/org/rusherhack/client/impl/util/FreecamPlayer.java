package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.render.Freecam;

import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.utils.PlayerUtils;

public final class FreecamPlayer extends LocalPlayer {
   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   @Override
   public boolean isLocalPlayer() {
      return false;
   }

   public FreecamPlayer() {
      super(Globals.mc, Globals.mc.level, Globals.mc.getConnection(), new StatsCounter(), Globals.mc.player.getRecipeBook(), Input.EMPTY, false);
      super.input = new ClientInput();
      this.copyPosition(Globals.mc.player);
      super.noPhysics = true;
   }

   @Override
   public boolean isSpectator() {
      return true;
   }

   @Override
   public void tick() {
      this.noPhysics = true;
      this.input.tick();
      double value = Freecam.freecam.speed.getValue();
      double[] doubles = PlayerUtils.getDirectionalSpeed(this, this.getYRot(), value);
      double d = this.input.keyPresses.jump() ? value : (this.input.keyPresses.shift() ? -value : 0.0);
      double d2 = doubles[0];
      this.move(MoverType.SELF, new Vec3(d2, d, doubles[1]));
   }

   @Override
   public boolean isControlledCamera() {
      return false;
   }

   @Override
   public boolean isColliding(BlockPos pos, BlockState state) {
      return false;
   }
}
