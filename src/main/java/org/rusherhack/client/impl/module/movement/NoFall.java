package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.manager.RotationManager;
import org.rusherhack.client.impl.util.enums.PacketActionMode;
import org.rusherhack.client.impl.util.switchmap.NoFallSwitchMap;
import org.rusherhack.client.impl.module.world.FastBreak;

import java.util.function.Predicate;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.entity.IMixinLivingEntity;
import org.rusherhack.client.api.accessors.world.IMixinBucketItem;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class NoFall extends ToggleableModule {
   private boolean releasingInput;
   private BlockPos blockPos;
   private final EnumSetting<NoFallMode> mode = new EnumSetting<>("Mode", NoFallMode.GRIM).onChange(a -> this.warnMissingItems = true);
   private final Timer timer = new Timer();
   private boolean warnMissingItems;
   private BlockHitResult blockHitResult;
   private final NumberSetting<Float> distance = new NumberSetting<>("Distance", 3.0F, 1.0F, 10.0F);
   private int prevItemSlot;
   private int bucketSlot;

   private float getDestroyProgress(BlockState state, BlockPos pos, ItemStack stack) {
      float f;
      if ((f = state.getDestroySpeed(Globals.mc.level, pos)) == -1.0F) {
         return 0.0F;
      }

      int n;
      float f2;
      if ((f2 = stack.getDestroySpeed(state)) > 1.0F && !stack.isEmpty() && (n = ItemEnchantHelper.getLevel(Enchantments.EFFICIENCY, stack)) > 0) {
         int n2 = n * n;
         f2 += n2 + 1;
      }

      if (MobEffectUtil.hasDigSpeed(Globals.mc.player)) {
         int n3 = MobEffectUtil.getDigSpeedAmplification(Globals.mc.player);
         f2 *= 1.0F + (n3 + 1) * 0.2F;
      }

      MobEffectInstance mobEffectInstance;
      if ((mobEffectInstance = Globals.mc.player.getEffect(MobEffects.MINING_FATIGUE)) != null) {
         f2 *= switch (mobEffectInstance.getAmplifier()) {
            case 0 -> 0.3F;
            case 1 -> 0.09F;
            case 2 -> 0.0027F;
            default -> 8.1E-4F;
         };
      }

      if (Globals.mc.player.isEyeInFluid(FluidTags.WATER) && !ItemEnchantHelper.hasAquaAffinity(Globals.mc.player)) {
         f2 /= 5.0F;
      }

      if (!Globals.mc.player.onGround()) {
         f2 /= 5.0F;
      }

      return f2 / f / (state.requiresCorrectToolForDrops() && !stack.isCorrectToolForDrops(state) ? 100.0F : 30.0F);
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.blockPos = null;
      this.bucketSlot = this.prevItemSlot = -1;
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe(stage = Stage.ALL, priority = -998)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.mode.getValue() == NoFallMode.LEGIT || this.mode.getValue() == NoFallMode.NEW_GRIM || event.getStage() == Stage.PRE) {
         if (this.mode.getValue() == NoFallMode.LEGIT || !Globals.mc.player.isFallFlying() && !(PlayerUtils.getFallDistance() < this.distance.getValue())) {
            if (Globals.mc.gameMode.getPlayerMode().isSurvival()) {
               switch ((NoFallMode)this.mode.getValue()) {
                  case PACKET:
                     event.setOnGround(true);
                     PlayerUtils.setFallDistance(0.0F);
                     return;
                  case GRIM:
                  default:
                     break;
                  case NEW_GRIM:
                     if (!event.getStage().equals(Stage.POST)) {
                        return;
                     }

                     if (RaycastHelper.clipFiltered(
                              new ClipContext(
                                 Globals.mc.player.position(),
                                 Globals.mc.player.position().add(Globals.mc.player.getDeltaMovement().multiply(1.5, 3.5, 1.5)),
                                 Block.OUTLINE,
                                 Fluid.NONE,
                                 Globals.mc.player
                              ),
                              a -> {
                                 if (!Globals.mc.level.getBlockState(a).getCollisionShape(Globals.mc.level, a).isEmpty()) {
                                    return true;
                                 } else {
                                    return false;
                                 }
                              }
                           )
                           .getType()
                        != Type.BLOCK) {
                        return;
                     }

                     Globals.mc
                        .player
                        .connection
                        .send(new ServerboundUseItemOnPacket(InteractionHand.OFF_HAND, BlockHitResult.miss(Vec3.ZERO, Direction.UP, BlockPos.ZERO), 0));
                     return;
                  case ANTI:
                     Vec3 vec = Globals.mc.player.getDeltaMovement();
                     Globals.mc.player.setDeltaMovement(vec.x, vec.y + 1.0, vec.z);
                     PlayerUtils.setFallDistance(0.0F);
                     return;
                  case TP:
                     if (this.hasBlockBelow()) {
                        BlockPos pos = this.findLandingPos();
                        PlayerUtils.setFallDistance(0.0F);
                        ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                        double x = pos.getX();
                        double y = pos.getY();
                        double z = pos.getZ();
                        clientPacketListener.send(new Pos(x, y, z, true, Globals.mc.player.horizontalCollision));
                        Globals.mc.player.setPos(pos.getX(), pos.getY(), pos.getZ());
                        Globals.mc.player.setOnGround(true);
                        return;
                     }
                     break;
                  case LEGIT:
                     switch (NoFallSwitchMap.ints[event.getStage().ordinal()]) {
                        case 1:
                           if (this.blockHitResult != null) {
                              RusherHackAPI.getRotationManager().updateRotation(this.blockHitResult, 180.0F);
                              return;
                           }
                           break;
                        case 2:
                           if (this.bucketSlot != -1) {
                              if (this.blockHitResult == null || !RusherHackAPI.getRotationManager().isLookingAt(this.blockHitResult)) {
                                 this.bucketSlot = -1;
                                 return;
                              }

                              InteractionHand hand = this.bucketSlot < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                              if (hand == InteractionHand.MAIN_HAND) {
                                 InventoryUtils.setHotbarSlot(this.bucketSlot - 36);
                              }

                              Globals.mc.gameMode.useItem(Globals.mc.player, hand);
                              this.bucketSlot = -1;
                           }

                           this.blockHitResult = null;
                     }
               }
            }
         }
      }
   }

   private BlockPos findLandingPos() {
      int n = Globals.mc.player.getBlockY();

      for (int i = n - 1; i > WorldUtils.getMinY(); i--) {
         BlockPos pos = new BlockPos(Globals.mc.player.getBlockX(), i, Globals.mc.player.getBlockZ());
         BlockState state;
         if (!(state = Globals.mc.level.getBlockState(pos)).isAir()) {
            if (state.getBlock() instanceof LiquidBlock) {
               int x = pos.getX();
               int y = pos.getY();
               return new BlockPos(x, y + 1, pos.getZ());
            }

            return pos;
         }
      }

      return Globals.mc.player.blockPosition();
   }

   @Override
   public void onEnable() {
      this.warnMissingItems = true;
      this.blockPos = null;
      this.bucketSlot = this.prevItemSlot = -1;
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (receive.getPacket() instanceof ClientboundPlayerPositionPacket && this.mode.getValue().equals(NoFallMode.NEW_GRIM)) {
         PlayerUtils.setFallDistance(0.0F);
      }
   }

   @Subscribe(priority = 1)
   private void onInputTick(EventInputTick event) {
      if (this.releasingInput) {
         event.getInput().release();
         if (Globals.mc.player.onGround() || PlayerUtils.isStuck() || Globals.mc.player.isInWater() || Globals.mc.player.isInLava()) {
            this.releasingInput = false;
         }
      }
   }

   private void cleanupPlacedBlock() {
      if (this.blockPos != null && (Globals.mc.player.onGround() || PlayerUtils.isStuck()) && this.timer.ticksPassed(5)) {
         BlockPos pos = this.blockPos;
         BlockState state;
         if ((state = Globals.mc.level.getBlockState(pos)).isAir()) {
            this.blockPos = null;
         } else {
            net.minecraft.world.level.block.Block block = state.getBlock();
            Predicate<ItemStack> predicate = a -> {
               if (block instanceof BucketPickup) {
                  Item item;
                  if ((item = a.getItem()) instanceof BucketItem && ((IMixinBucketItem)((BucketItem)item)).getContent() == Fluids.EMPTY) {
                     return true;
                  } else {
                     return false;
                  }
               } else if (this.getDestroyProgress(state, pos, a) >= 1.0F) {
                  return true;
               } else {
                  return false;
               }
            };
            int n = InventoryUtils.findItem(predicate, true, true);
            if (FastBreak.INSTANCE.isToggled() && FastBreak.INSTANCE.mode2.getValue() == PacketActionMode.PACKET) {
               n = InventoryUtils.getSelectedHotbarSlot() + 36;
            }

            if (n < 36) {
               this.blockPos = null;
            } else if (!(RotationHelper.eyeDistanceTo(pos) > PlayerUtils.getBlockReach())) {
               IRotationManager rotationManager = RusherHackAPI.getRotationManager();
               rotationManager.updateRotation(pos);
               BlockHitResult hit;
               if ((hit = rotationManager.getLookRaycast(pos)).getType() != Type.MISS) {
                  InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                  int n2 = InventoryUtils.getSelectedHotbarSlot();
                  if (hand == InteractionHand.MAIN_HAND) {
                     InventoryUtils.setHotbarSlot(n - 36);
                  }

                  NoFall noFall;
                  if (block instanceof BucketPickup) {
                     noFall = this;
                     this.bucketSlot = n;
                     this.blockHitResult = hit;
                  } else {
                     Globals.mc.gameMode.continueDestroyBlock(hit.getBlockPos(), hit.getDirection());
                     InventoryUtils.setHotbarSlot(n2);
                     noFall = this;
                  }

                  noFall.blockPos = null;
               }
            }
         }
      }
   }

   public static void swapAndClose(int n, int n2) {
      Globals.mc.gameMode.handleInventoryMouseClick(Globals.mc.player.containerMenu.containerId, n, n2, ClickType.SWAP, Globals.mc.player);
      Globals.mc.gameMode.tick();
      if (!(Globals.mc.screen instanceof AbstractContainerScreen)) {
         Globals.mc.player.connection.send(new ServerboundContainerClosePacket(Globals.mc.player.containerMenu.containerId));
      }
   }

   public NoFall() {
      super("NoFall", "Stops fall damage on some servers", ModuleCategory.MOVEMENT);
      this.bucketSlot = -1;
      this.prevItemSlot = -1;
      this.registerSettings(this.mode, this.distance);
   }

   private float estimateFallDamage(BlockState state) {
      if (state.is(BlockTags.FALL_DAMAGE_RESETTING)) {
         return 0.0F;
      }

      net.minecraft.world.level.block.Block block;
      if (!((block = state.getBlock()) instanceof PowderSnowBlock) && (!(block instanceof SlimeBlock) || Globals.mc.player.isSuppressingBounce())) {
         float f = Math.max(PlayerUtils.getFallDistance(), 10.0F);
         float f2 = 1.0F;
         if (block instanceof BedBlock) {
            f *= 0.5F;
         } else if (block instanceof HayBlock) {
            f2 = 0.2F;
         } else if (block instanceof HoneyBlock) {
            f2 = 0.2F;
         } else if (block instanceof PointedDripstoneBlock
            && state.getValue(PointedDripstoneBlock.TIP_DIRECTION) == Direction.UP
            && state.getValue(PointedDripstoneBlock.THICKNESS) == DripstoneThickness.TIP) {
            f += 2.0F;
            f2 = 2.0F;
         }

         float f3;
         if ((f3 = ((IMixinLivingEntity)Globals.mc.player).invokeCalculateFallDamage(f, f2)) <= 0.0F) {
            return 0.0F;
         }

         float f4;
         if ((f4 = ItemEnchantHelper.getDamageProtection(Globals.mc.player, Globals.mc.player.damageSources().fall())) > 0.0F) {
            f3 = CombatRules.getDamageAfterMagicAbsorb(f3, f4);
         }

         return f3;
      } else {
         return 0.0F;
      }
   }

   @Subscribe(priority = 1000)
   private void onUpdate(EventUpdate event) {
      BlockPos pos = null;
      long l = 133773859076795L;
      if (Globals.mc.gameMode.getPlayerMode().isSurvival()) {
         switch (this.mode.getValue().ordinal()) {
            case 1:
               if (!Globals.mc.player.isFallFlying() && !(PlayerUtils.getFallDistance() < this.distance.getValue())) {
                  Globals.mc
                     .player
                     .connection
                     .send(
                        new PosRot(
                           Globals.mc.player.getX(),
                           Globals.mc.player.getY() + 1.0E-9,
                           Globals.mc.player.getZ(),
                           Globals.mc.player.getYRot(),
                           Globals.mc.player.getXRot(),
                           Globals.mc.player.onGround(),
                           Globals.mc.player.horizontalCollision
                        )
                     );
                  PlayerUtils.setFallDistance(0.0F);
                  return;
               }

               return;
            case 5:
               this.bucketSlot = -1;
               this.cleanupPlacedBlock();
               if (this.prevItemSlot != -1 && this.blockPos == null && this.timer.ticksPassed(5)) {
                  NoFall noFall;
                  if (this.prevItemSlot < 36) {
                     noFall = this;
                     swapAndClose(this.prevItemSlot, InventoryUtils.getSelectedHotbarSlot());
                  } else {
                     noFall = this;
                     InventoryUtils.setHotbarSlot(this.prevItemSlot - 36);
                  }

                  noFall.prevItemSlot = -1;
               }

               float f = this.estimateFallDamage(Blocks.OBSIDIAN.defaultBlockState());
               BlockPos pos2 = null;
               float f2 = 0.0F;
               int n = Globals.mc.player.getBlockY();
               int n2;
               n = n2 = n - 1;

               while (true) {
                  if (n <= WorldUtils.getMinY()) {
                     pos = pos2;
                     break;
                  }

                  Vec3 vec = Globals.mc.player.position().add(Globals.mc.player.getDeltaMovement());
                  BlockPos pos3 = new BlockPos(Mth.floor(vec.x), n2, Mth.floor(vec.z));
                  BlockState state;
                  if (!(state = Globals.mc.level.getBlockState(pos3)).isAir()
                     && (!state.getCollisionShape(Globals.mc.level, pos3).isEmpty() || !WorldUtils.isReplaceble(pos3.below()))) {
                     pos = pos2 = pos3.above();
                     f2 = this.estimateFallDamage(state);
                     break;
                  }

                  n = --n2;
               }

               if (pos == null) {
                  return;
               }

               int n3 = -1;
               int n4 = 3827;
               float f3 = f2;
               long l2 = 2494892959100783198L ^ l;
               boolean flag = false;
               int n5;
               n4 = n5 = 45;

               while (true) {
                  boolean flag2;
                  if (n4 >= 9) {
                     if (n5 != 35 || n3 == -1) {
                        ItemStack stack;
                        label146:
                        if (!(stack = Globals.mc.player.inventoryMenu.getSlot(n5).getItem()).isEmpty()) {
                           float f4;
                           if ((f4 = this.scoreFallItem(stack)) <= f3) {
                              Item item;
                              if ((item = stack.getItem()) instanceof BlockItem) {
                                 BlockItem blockItem = (BlockItem)item;
                                 VoxelShape shape;
                                 if (PlayerUtils.getFallDistance() >= this.distance.getValue()
                                    && (
                                       (shape = blockItem.getBlock().defaultBlockState().getCollisionShape(Globals.mc.level, pos2)).isEmpty()
                                          || !Globals.mc.level.isUnobstructed(null, shape.move(pos2.getX(), pos2.getY(), pos2.getZ()))
                                    )) {
                                    break label146;
                                 }
                              }

                              n3 = n5;
                              f3 = f4;
                           }

                           if (f4 < f) {
                              flag = true;
                           }
                        }

                        n4 = --n5;
                        continue;
                     }

                     flag2 = flag;
                  } else {
                     flag2 = flag;
                  }

                  if (!flag2 && this.warnMissingItems) {
                     this.sendNotification(NotificationType.ERROR, "You have no items to prevent fall damage in your inventory!");
                  }

                  this.warnMissingItems = false;
                  if (Globals.mc.player.isFallFlying() || PlayerUtils.getFallDistance() < this.distance.getValue()) {
                     this.releasingInput = false;
                     return;
                  }

                  if (f2 < f) {
                     this.releasingInput = true;
                     return;
                  }

                  if (this.timer.ticksPassed(100)) {
                     this.blockPos = null;
                  }

                  if (this.blockPos != null) {
                     return;
                  }

                  if (n3 == -1) {
                     return;
                  }

                  Item item2;
                  BlockItem blockItem2;
                  if ((item2 = Globals.mc.player.inventoryMenu.getSlot(n3).getItem().getItem()) instanceof BlockItem
                     && (blockItem2 = (BlockItem)item2).getBlock() == Blocks.SLIME_BLOCK) {
                     Globals.mc.player.setShiftKeyDown(false);
                  }

                  double d = PlayerUtils.getBlockReach() + 3.0;
                  VoxelShape shape2 = Shapes.empty();
                  this.blockHitResult = InteractionHelper.getPlaceBlockHit(pos2, shape2, true, true, d);
                  if (this.blockHitResult == null) {
                     return;
                  }

                  this.releasingInput = true;
                  RotationManager rotationManager;
                  (rotationManager = (RotationManager)RusherHackAPI.getRotationManager()).updateRotation(this.blockHitResult, 180.0F);
                  if (RotationHelper.distanceToPlayer(this.blockHitResult.getLocation()) > PlayerUtils.getBlockReach()) {
                     return;
                  }

                  BlockHitResult hit = item2 instanceof BucketItem
                     ? rotationManager.raycastBlock(this.blockHitResult.getBlockPos(), rotationManager.serverYaw, rotationManager.serverPitch)
                     : rotationManager.getLookRaycast(this.blockHitResult.getBlockPos());
                  if (hit.getType() == Type.MISS) {
                     return;
                  }

                  InteractionHand hand = n3 < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                  if (hand == InteractionHand.MAIN_HAND) {
                     if (this.prevItemSlot == -1) {
                        this.prevItemSlot = n3 < 36 ? n3 : InventoryUtils.getSelectedHotbarSlot() + 36;
                     }

                     if (n3 < 36) {
                        swapAndClose(n3, InventoryUtils.getSelectedHotbarSlot());
                        n3 = InventoryUtils.getSelectedHotbarSlot() + 36;
                     }

                     InventoryUtils.setHotbarSlot(n3 - 36);
                  }

                  NoFall noFall2;
                  if (!(item2 instanceof BucketItem)) {
                     noFall2 = this;
                     InteractionHelper.placeBlock(hit, hand, true);
                  } else {
                     noFall2 = this;
                     this.bucketSlot = n3;
                  }

                  noFall2.releasingInput = true;
                  this.blockPos = pos2;
                  this.timer.reset();
                  break;
               }
         }
      }
   }

   private float scoreFallItem(ItemStack stack) {
      Item item;
      if ((item = stack.getItem()) instanceof BucketItem) {
         net.minecraft.world.level.material.Fluid fluid;
         if ((fluid = ((IMixinBucketItem)((BucketItem)item)).getContent()) == Fluids.WATER && !Dimension.NETHER.isLoaded()) {
            return 0.0F;
         }

         if (fluid == Fluids.LAVA && Globals.mc.player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return 0.0F;
         }
      } else if (item instanceof BlockItem) {
         net.minecraft.world.level.block.Block block;
         if ((block = ((BlockItem)item).getBlock()).defaultBlockState().getCollisionShape(Globals.mc.level, BlockPos.ZERO).isEmpty()) {
            return 999.0F;
         }

         if (block == Blocks.SLIME_BLOCK) {
            return 0.1F;
         }

         return this.estimateFallDamage(block.defaultBlockState()) + (Globals.mc.player.hasEffect(MobEffects.JUMP_BOOST) ? 0.1F : 0.0F);
      }

      return 999.0F;
   }

   private boolean hasBlockBelow() {
      int n = Globals.mc.player.getBlockY();

      for (int i = n - 1; i > WorldUtils.getMinY(); i--) {
         BlockPos pos = new BlockPos(Globals.mc.player.getBlockX(), i, Globals.mc.player.getBlockZ());
         if (!Globals.mc.level.getBlockState(pos).isAir()) {
            return true;
         }
      }

      return false;
   }
}
