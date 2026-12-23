package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.module.movement.Speed;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.SortedSet;
import java.util.TreeSet;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.TargetUtils;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.ExplosionDamageHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.client.api.accessors.world.IMixinClientLevel;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.system.IServerState;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.events.game.EventBlockUpdate;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;
import org.rusherhack.core.utils.Timer;

public final class AutoSurround extends ToggleableModule {
   private final EnumSetting<AutoSurroundMode> mode = new EnumSetting<>("Mode", AutoSurroundMode.ACTIVE).onChange(a -> {
      if (Globals.mc.player != null) {
         this.vec3 = Globals.mc.player.position();
      }
   });
   private final ColorSetting colorSetting;
   private final BooleanSetting disableOnDeath = new BooleanSetting("DisableOnDeath", true);
   private final BooleanSetting antiFacePlace = new BooleanSetting("AntiFacePlace", false).setVisibility(() -> this.mode.getValue() != AutoSurroundMode.MACRO && this.antiCity.getValue() != AutoSurroundAntiCity.OFF);
   private Vec3 vec3;
   private final BooleanSetting swap = new BooleanSetting("Swap", "Automatically swaps to obsidian", true);
   private int predictionSequence;
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private int prevSlot;
   private final BooleanSetting raytrace = new BooleanSetting("Raytrace", false);
   private BlockHitResult blockHitResult;
   private final NumberSetting<Float> width = new NumberSetting<>("Width", "Width of outline", 2.0F, 0.1F, 3.0F);
   private final NumberSetting<Integer> placeDelay = new NumberSetting<>("PlaceDelay", 0, 0, 20).setVisibility(() -> !(Boolean)this.instant.getValue());
   private final BooleanSetting strict = new BooleanSetting("Strict", true);
   private final BooleanSetting center = new BooleanSetting("Center", "Centers the player", false);
   private final Timer timer = new Timer();
   private final BooleanSetting instant = new BooleanSetting("Instant", "Instantly place surround blocks", false);
   private final Timer timer2 = new Timer();
   private final BooleanSetting depthTest = new BooleanSetting("DepthTest", "Hide hidden sides", false);
   private final BooleanSetting grim = new BooleanSetting("Grim", "Grim bypass for instant rotations", false);
   private BlockPos blockPos;
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());
   private final NumberSetting<Integer> moveDelay = new NumberSetting<>("MoveDelay", 10, 0, 20).setVisibility(() -> {
      if (this.mode.getValue() == AutoSurroundMode.ACTIVE) {
         return true;
      } else {
         return false;
      }
   });
   private SortedSet<BlockPos> surroundPositions;
   public static AutoSurround INSTANCE;
   private final BooleanSetting dynamic = new BooleanSetting("Dynamic", "Widen surround if necessary", true).setVisibility(() -> !((Boolean)this.center.getValue() && !(Boolean)this.strict.getValue()));
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0).setVisibility(() -> !(Boolean)this.instant.getValue());
   private final BooleanSetting silent = new BooleanSetting("Silent", "Swap server side only", true);
   private final BooleanSetting sync = new BooleanSetting("Sync", false);
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final EnumSetting<AutoSurroundTiming> timing = new EnumSetting<>("Timing", "Rotation timing method used for placements", AutoSurroundTiming.VANILLA).setVisibility(() -> !(Boolean)this.instant.getValue());
   private final BooleanSetting strictDir = new BooleanSetting("StrictDir", true);
   private final EnumSetting<AutoSurroundAntiCity> antiCity = new EnumSetting<>("AntiCity", AutoSurroundAntiCity.OFF).setVisibility(() -> this.mode.getValue() != AutoSurroundMode.MACRO);

   @Subscribe(priority = -4)
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.disableOnDeath.getValue() && Globals.mc.player.getHealth() <= 0.0) {
         this.toggle();
      } else {
         BlockStatePredictionHandler blockStatePredictionHandler;
         BlockStatePredictionHandler blockStatePredictionHandler2 = blockStatePredictionHandler = ((IMixinClientLevel)Globals.mc.level).invokeGetBlockStatePredictionHandler();
         this.predictionSequence = blockStatePredictionHandler.startPredicting().currentSequence();
         blockStatePredictionHandler2.close();
         if (this.mode.getValue() == AutoSurroundMode.ACTIVE) {
            if (PlayerUtils.getInput().hasHorizontalInput()) {
               this.timer.reset();
            }

            if (!this.timer.ticksPassed(this.moveDelay.getValue())) {
               this.surroundPositions.clear();
               return;
            }
         }

         if (this.mode.getValue() != AutoSurroundMode.UNTIL_MOVE || !(RotationHelper.distanceToPlayer(this.vec3) > 0.9) && !(Globals.mc.player.getDeltaMovement().y > 0.0)) {
            int n;
            if ((n = InventoryUtils.findItem(Items.OBSIDIAN, true, true)) < 36) {
               if (this.mode.getValue() == AutoSurroundMode.MACRO) {
                  this.sendNotification(NotificationType.ERROR, "You have no obsidian in your hotbar!");
                  this.toggle();
               }
            } else if (!(Boolean)this.swap.getValue() && n != InventoryUtils.getSelectedHotbarSlot() + 36 && n != 45) {
               if (this.mode.getValue() == AutoSurroundMode.MACRO) {
                  this.sendNotification(NotificationType.ERROR, "You are not holding obsidian!");
                  this.toggle();
               }
            } else {
               this.surroundPositions = this.computeSurroundPositions();
               this.blockPos = null;
               this.blockHitResult = null;
               if (!AutoTotem.INSTANCE.isActive()) {
                  if (this.isSurroundComplete()) {
                     this.handleAntiCity();
                  } else {
                     if ((Boolean)this.center.getValue() && this.canCenter()) {
                        double d = Globals.mc.player.getBlockX() + 0.5;
                        double d2 = Globals.mc.player.getBlockZ() + 0.5;
                        double d3 = Globals.mc.player.getX() - d;
                        double d4 = Globals.mc.player.getZ() - d2;

                        for (double d5 = d3; Math.abs(d5) >= 0.2 || Math.abs(d4) >= 0.2; d5 = d3) {
                           Globals.mc
                              .player
                              .setPos(
                                 Globals.mc.player.getX() + MathUtils.clamp(-d3, -0.1, 0.1),
                                 Globals.mc.player.getY(),
                                 Globals.mc.player.getZ() + MathUtils.clamp(-d4, -0.1, 0.1)
                              );
                           d3 = Globals.mc.player.getX() - d;
                           d4 = Globals.mc.player.getZ() - d2;
                        }
                     }

                     Iterator it = this.surroundPositions.iterator();
                     AutoSurround autoSurround;

                     while (true) {
                        if (!it.hasNext()) {
                           autoSurround = this;
                           break;
                        }

                        BlockPos pos;
                        BlockHitResult hit;
                        BlockHitResult hit2;
                        label106: {
                           pos = (BlockPos)it.next();
                           if ((hit = this.getPlaceHit(pos)) == null && !TargetUtils.isSolid(pos)) {
                              Direction[] directions;
                              int n2 = (directions = Direction.values()).length;

                              for (int i = 0; i < n2; i++) {
                                 Direction dir = directions[i];
                                 BlockPos pos2 = pos.relative(dir);
                                 if ((hit = this.getPlaceHit(pos2)) != null) {
                                    hit2 = hit;
                                    break label106;
                                 }
                              }
                           }

                           hit2 = hit;
                        }

                        if (hit2 == null) {
                        } else {
                           this.blockPos = pos;
                           this.blockHitResult = hit;
                           if (!(Boolean)this.instant.getValue()) {
                              autoSurround = this;
                              break;
                           }

                           if ((Boolean)this.rotate.getValue()) {
                              this.rotateToHit(this.blockHitResult, n);
                           }

                           this.placeBlock(this.blockHitResult, n);
                        }
                     }

                     if (autoSurround.blockHitResult == null) {
                        if (this.mode.getValue() == AutoSurroundMode.MACRO) {
                           this.toggle();
                        }

                        this.handleAntiCity();
                     } else if (!(Boolean)this.instant.getValue()) {
                        if ((Boolean)this.rotate.getValue()) {
                           this.rotateToHit(this.blockHitResult, n);
                        }

                        if (this.timing.getValue() == AutoSurroundTiming.VANILLA) {
                           this.placeBlock(this.blockHitResult, n);
                        }
                     }
                  }
               }
            }
         } else {
            this.toggle();
         }
      }
   }

   private boolean isSurroundComplete() {
      Iterator it = this.surroundPositions.iterator();

      label21:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            BlockPos pos;
            if (TargetUtils.isSolid(pos = (BlockPos)it.next())) {
               continue label21;
            }

            if (TargetUtils.isUnobstructed(pos)) {
               return false;
            }
         }

         return true;
      }
   }

   private void placeInstant(BlockPos pos) {
      int n;
      if ((n = InventoryUtils.findItem(Items.OBSIDIAN, true, true)) >= 36
         && ((Boolean)this.swap.getValue() || n == InventoryUtils.getSelectedHotbarSlot() + 36 || n == 45)) {
         BlockHitResult hit;
         if ((hit = this.getPlaceHit(pos)) != null) {
            this.blockPos = pos;
            this.blockHitResult = hit;
            if ((Boolean)this.rotate.getValue()) {
               this.rotateToHit(this.blockHitResult, n);
            }

            this.placeBlock(this.blockHitResult, n);
         }
      }
   }

   private SortedSet<BlockPos> computeSurroundPositions() {
      Player player;
      TreeSet treeSet = (player = TargetUtils.getNearestPlayer(Globals.mc.player)) != null ? new TreeSet<>(Comparator.comparingDouble(a -> {
         BlockPos pos = (BlockPos)a;
         Player player2 = player;
         return player2.distanceToSqr(Vec3.atCenterOf(pos));
      })) : new TreeSet();
      boolean flag = (Boolean)this.center.getValue() && this.canCenter();

      BlockPos pos2 = Globals.mc.player.blockPosition();
      if (Math.abs(Globals.mc.player.getY() - Math.floor(Globals.mc.player.getY())) > 0.2) {
         pos2 = pos2.above();
      }

      BlockPos[] positions;
      int n = (positions = ExplosionDamageHelper.getCrystalOffsets(pos2, false)).length;

      for (int i = 0; i < n; i++) {
         BlockPos pos3 = positions[i];
         if (this.canPlaceWithoutEntity(pos3, flag)) {
            treeSet.add(pos3);
         } else if ((Boolean)this.dynamic.getValue() && !flag) {
            BlockPos[] positions2;
            int n2 = (positions2 = ExplosionDamageHelper.getCrystalOffsets(pos3, false)).length;

            for (int j = 0; j < n2; j++) {
               BlockPos pos4 = positions2[j];
               if (this.canPlaceWithoutEntity(pos4, false)) {
                  treeSet.add(pos4);
               } else {
                  BlockPos[] positions3;
                  int n3 = (positions3 = ExplosionDamageHelper.getCrystalOffsets(pos4, false)).length;

                  for (int k = 0; k < n3; k++) {
                     BlockPos pos5 = positions3[k];
                     if (this.canPlaceWithoutEntity(pos5, false)) {
                        treeSet.add(pos5);
                     }
                  }
               }
            }
         }
      }

      return treeSet;
   }

   public boolean isActive() {
      if (this.isToggled() && this.blockPos != null) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null && (Boolean)this.returnSetting.getValue() && this.prevSlot != -1) {
         InventoryUtils.setHotbarSlot(this.prevSlot);
      }
   }

   private boolean canPlaceWithoutEntity(BlockPos pos, boolean flag) {
      VoxelShape shape = Shapes.block().move(pos.getX(), pos.getY(), pos.getZ());
      Iterator it = Globals.mc.level.getEntities(null, shape.bounds()).iterator();

      label38:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Entity entity;
            if ((entity = (Entity)it.next()) instanceof EndCrystal) {
               it2 = it;
            } else {
               if (entity.isRemoved()) {
                  continue label38;
               }

               if (entity.blocksBuilding) {
                  AABB box;
                  VoxelShape shape2;
                  if (flag && entity.equals(Globals.mc.player)) {
                     box = ((IMixinEntity)entity).getDimensions().makeBoundingBox(entity.getBlockX() + 0.5, entity.getY(), entity.getBlockZ() + 0.5);
                     shape2 = shape;
                  } else {
                     box = entity.getBoundingBox();
                     shape2 = shape;
                  }

                  if (Shapes.joinIsNotEmpty(shape2, Shapes.create(box), BooleanOp.AND)) {
                     return false;
                  }
                  continue label38;
               }

               it2 = it;
            }
         }

         return true;
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onBlockUpdate(EventBlockUpdate event) {
      if ((Boolean)this.instant.getValue() && event.getBlockState().isAir()) {
         BlockPos pos = event.getBlockPos();
         if (this.surroundPositions.contains(pos)) {
            this.placeInstant(pos);
         }
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (!(Boolean)this.instant.getValue() && this.timing.getValue() == AutoSurroundTiming.SEQUENTIAL && this.blockHitResult != null) {
         int n;
         if ((n = InventoryUtils.findItem(Items.OBSIDIAN, true, true)) < 36
            || !(Boolean)this.swap.getValue() && n != InventoryUtils.getSelectedHotbarSlot() + 36 && n != 45) {
            return;
         }

         this.placeBlock(this.blockHitResult, n);
      }

      if (this.isSurroundComplete() || this.blockPos == null) {
         if ((Boolean)this.returnSetting.getValue() && this.prevSlot != -1) {
            InventoryUtils.setHotbarSlot(this.prevSlot);
            this.prevSlot = -1;
         }

         if (this.mode.getValue() == AutoSurroundMode.MACRO) {
            this.toggle();
         }
      }
   }

   private void handleAntiCity() {
      if (this.mode.getValue() != AutoSurroundMode.MACRO && this.antiCity.getValue() != AutoSurroundAntiCity.OFF) {
         switch ((AutoSurroundAntiCity)this.antiCity.getValue()) {
            case EXPLODE:
               MobEffectInstance mobEffectInstance = Globals.mc.player.getEffect(MobEffects.WEAKNESS);
               MobEffectInstance mobEffectInstance2 = Globals.mc.player.getEffect(MobEffects.STRENGTH);
               if (mobEffectInstance != null && (mobEffectInstance2 == null || mobEffectInstance.getAmplifier() >= mobEffectInstance2.getAmplifier()) && !ItemUtils.isSword(Globals.mc.player.getMainHandItem())) {
                  return;
               } else {
                  EndCrystal endCrystal = null;
                  Iterator it = WorldUtils.getEntities(a -> a instanceof EndCrystal).iterator();

                  EndCrystal endCrystal2;
                  while (true) {
                     if (!it.hasNext()) {
                        endCrystal2 = endCrystal;
                        break;
                     }

                     EndCrystal endCrystal3 = (EndCrystal)((Entity)it.next());
                     if (!(Boolean)this.antiFacePlace.getValue() && this.surroundPositions.contains(endCrystal3.blockPosition().below())) {
                        endCrystal2 = endCrystal = endCrystal3;
                        break;
                     }

                     Iterator it2 = this.surroundPositions.iterator();

                     while (it2.hasNext()) {
                        BlockPos[] positions;
                        int n = (positions = ExplosionDamageHelper.getCrystalOffsets((BlockPos)it2.next(), false)).length;
                        int n2;
                        int n3 = n2 = 0;

                        while (true) {
                           if (n3 >= n) {
                              endCrystal2 = endCrystal;
                              break;
                           }

                           if (positions[n2].equals(endCrystal3.blockPosition())) {
                              endCrystal2 = endCrystal = endCrystal3;
                              break;
                           }

                           n3 = ++n2;
                        }

                        if (endCrystal2 != null) {
                           break;
                        }
                     }
                  }

                  if (endCrystal2 == null) {
                     return;
                  } else {
                     if ((Boolean)this.rotate.getValue()) {
                        if ((Boolean)this.instant.getValue()) {
                           float[] floats = RotationUtils.getRotations(RaycastHelper.getClosestPointOnEntity(endCrystal, true));
                           float f = floats[0];
                           Globals.mc.player.connection.send(new Rot(f, floats[1], Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
                        } else {
                           RusherHackAPI.getRotationManager().updateRotation(endCrystal, this.speed.getValue());
                           if (!RusherHackAPI.getRotationManager().isLookingAt(endCrystal)) {
                              return;
                           }
                        }
                     }

                     Globals.mc.gameMode.attack(Globals.mc.player, endCrystal);
                     Globals.mc.player.swing(InteractionHand.MAIN_HAND);
                     return;
                  }
               }
            case EXPAND:
               int n4;
               if ((n4 = InventoryUtils.findItem(Items.OBSIDIAN, true, true)) < 36
                  || !(Boolean)this.swap.getValue() && n4 != InventoryUtils.getSelectedHotbarSlot() + 36 && n4 != 45) {
                  return;
               } else {
                  BlockHitResult hit = null;
                  Iterator it3 = this.surroundPositions.iterator();

                  BlockHitResult hit2;
                  while (true) {
                     if (!it3.hasNext()) {
                        hit2 = hit;
                        break;
                     }

                     BlockPos pos = (BlockPos)it3.next();
                     ArrayList list = new ArrayList<>(Arrays.asList(ExplosionDamageHelper.getCrystalOffsets(pos, false)));
                     if ((Boolean)this.antiFacePlace.getValue()) {
                        list.add(pos.above());
                     }

                     Iterator it4 = list.iterator();

                     while (true) {
                        if (!it4.hasNext()) {
                           hit2 = hit;
                           break;
                        }

                        BlockPos pos2 = (BlockPos)it4.next();
                        if ((hit = this.getPlaceHit(pos2)) != null) {
                           hit2 = hit;
                           break;
                        }
                     }

                     if (hit2 != null) {
                        hit2 = hit;
                        break;
                     }
                  }

                  if (hit2 == null) {
                     return;
                  } else {
                     this.placeBlock(hit, n4);
                  }
               }
         }
      }
   }

   @Override
   public void onEnable() {
      this.surroundPositions.clear();
      this.blockPos = null;
      this.blockHitResult = null;
      this.prevSlot = -1;
      if (Globals.mc.player != null) {
         this.vec3 = Globals.mc.player.position();
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onEntityRemove(EventEntity$Remove remove) {
      if ((Boolean)this.instant.getValue()) {
         Entity entity;
         EndCrystal endCrystal;
         if ((entity = remove.getEntity()) instanceof EndCrystal && !(RotationHelper.distanceToPlayer((endCrystal = (EndCrystal)entity).blockPosition()) > 3.0F)) {
            BlockPos pos = endCrystal.blockPosition();
            if (this.surroundPositions.contains(pos)) {
               this.placeInstant(pos);
            } else {
               BlockPos[] positions;
               int n = (positions = ExplosionDamageHelper.getCrystalOffsets(pos, true)).length;

               for (int i = 0; i < n; i++) {
                  BlockPos pos2 = positions[i];
                  if (this.surroundPositions.contains(pos2) && !TargetUtils.isSolid(pos2)) {
                     this.placeInstant(pos2);
                  }
               }
            }
         }
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   private void placeBlock(BlockHitResult hit, int n) {
      if ((Boolean)this.instant.getValue() || RusherHackAPI.getRotationManager().isLookingAt(hit) && this.timer2.ticksPassed(this.placeDelay.getValue())) {
         InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         if (this.prevSlot == -1 || (Boolean)this.silent.getValue()) {
            this.prevSlot = InventoryUtils.getSelectedHotbarSlot();
         }

         if (hand == InteractionHand.MAIN_HAND) {
            InventoryUtils.setHotbarSlot(n - 36);
         }

         if ((Boolean)this.rotate.getValue() && (Boolean)this.instant.getValue()) {
            this.rotateToHit(hit, n);
         }

         AutoSurround autoSurround;
         boolean flag;
         if ((Boolean)this.instant.getValue() && !(Boolean)this.sync.getValue()) {
            flag = false;
            autoSurround = this;
         } else {
            flag = true;
            autoSurround = this;
         }

         InteractionHelper.placeBlock(hit, hand, true, flag, autoSurround.predictionSequence);
         this.timer2.reset();
         if ((Boolean)this.silent.getValue()) {
            InventoryUtils.setHotbarSlot(this.prevSlot);
            this.prevSlot = -1;
         }
      }
   }

   public AutoSurround() {
      super("AutoSurround", "Automatically surrounds your feet with obsidian", ModuleCategory.COMBAT);
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.surroundPositions = new TreeSet<>();
      this.prevSlot = -1;
      this.vec3 = Vec3.ZERO;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "isActive", this::isActive);
      this.center.setHidden(true);
      this.dynamic.setHidden(true);
      this.center.addSubSettings(new Setting[]{this.strict});
      this.instant.addSubSettings(this.grim, this.sync);
      this.rotate.addSubSettings(this.speed, this.timing);
      this.swap.addSubSettings(this.silent, this.returnSetting);
      this.render.addSubSettings(this.colorSetting, this.width, this.depthTest);
      this.registerSettings(this.mode, this.moveDelay, this.center, this.dynamic, this.instant, this.placeDelay, this.strictDir, this.raytrace, this.rotate, this.swap, this.antiCity, this.antiFacePlace, this.disableOnDeath, this.render);
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());
         renderer.setLineWidth(this.width.getValue());
         renderer.setDepthTest((Boolean)this.depthTest.getValue());
         Iterator it = this.surroundPositions.iterator();

         while (it.hasNext()) {
            BlockPos pos;
            if ((TargetUtils.isSolid(pos = (BlockPos)it.next()) || !TargetUtils.isUnobstructed(pos)) && !pos.equals(this.blockPos)) {
            } else {
               boolean flag = pos.equals(this.blockPos);
               renderer.drawBox(pos, flag, true, this.colorSetting.getValueRGB());
            }
         }

         renderer.end();
      }
   }

   private void rotateToHit(BlockHitResult hit, int n) {
      RusherHackAPI.getRotationManager().updateRotation(hit, this.speed.getValue());
      if ((Boolean)this.instant.getValue()) {
         IServerState serverState = RusherHackAPI.getServerState();
         float[] floats = RotationUtils.getRotations(hit.getLocation());
         if (RusherHackAPI.getRotationManager().isLookingAt(hit)) {
            return;
         }

         if (serverState.getPlayerX() != Globals.mc.player.getX() || serverState.getPlayerZ() != Globals.mc.player.getZ()) {
            ClientPacketListener clientPacketListener = Globals.mc.player.connection;
            double x = Globals.mc.player.getX();
            double y = Globals.mc.player.getY();
            double z = Globals.mc.player.getZ();
            float f = floats[0];
            clientPacketListener.send(new PosRot(x, y, z, f, floats[1], Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
            return;
         }

         if ((Boolean)this.grim.getValue()) {
            ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
            InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            float f2 = floats[0];
            Globals.mc.player.connection.send(new ServerboundUseItemPacket(hand, 0, f2, floats[1]));
            return;
         }

         float f3 = floats[0];
         Globals.mc.player.connection.send(new Rot(f3, floats[1], Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
      }
   }

   private boolean canCenter() {
      if ((Boolean)this.strict.getValue() && PlayerUtils.isStuck()) {
         return false;
      }

      return true;
   }

   private BlockHitResult getPlaceHit(BlockPos pos) {
      return InteractionHelper.getPlaceBlockHit(pos, (Boolean)this.strictDir.getValue(), (Boolean)this.raytrace.getValue(), PlayerUtils.getBlockReach());
   }
}