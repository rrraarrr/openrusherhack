package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.baritone.AutoSorterGoal;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;
import org.rusherhack.client.impl.util.AutoSorterChest;
import org.rusherhack.client.impl.util.AutoSorterChestGroup;
import org.rusherhack.client.impl.util.enums.AutoSorterMatchMode;
import org.rusherhack.client.impl.util.enums.AutoSorterState;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalNear;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.gui.IMixinShulkerBoxMenu;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.screen.EventScreen$Change;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoSorter extends ToggleableModule {
   private final BooleanSetting active = new BooleanSetting("Active", false);
   private int chestOpenCooldown;
   private final NumberSetting<Integer> chestLoadDelay = new NumberSetting<>("ChestLoadDelay", 20, 0, 20);
   private BlockPos blockPos;
   private AutoSorterChest openChest;
   private int actionCooldown;
   private long lastUpdateTime;
   private final BooleanSetting autoClose = new BooleanSetting("AutoClose", false);
   private final HashSet<AutoSorterChest> autoSorterChestSet;
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 1, 0, 4);
   private final HashSet<AutoSorterChestGroup> autoSorterChestGroupSet;
   private final EnumSetting<AutoSorterSelection> selection = new EnumSetting<>("Selection", AutoSorterSelection.PUT);
   private AutoSorterState autoSorterState;
   private BlockPos blockPos2;
   private long lastInteractTime;
   private final NumberSetting<Integer> chestOpenDelay = new NumberSetting<>("ChestOpenDelay", 20, 0, 20);
   private final Timer timer = new Timer();
   private AutoSorterChest targetChest;
   private final BooleanSetting render = new BooleanSetting("Render", true);
   public final BooleanSetting booleanSetting;
   public final EnumSetting<AutoSorterMatchMode> sortMode = new EnumSetting<>("SortMode", AutoSorterMatchMode.EXACT);
   private long lastPathTime;

   private AutoSorterState selectNextState() {
      AutoSorterChest autoSorterChest;
      if (!InventoryUtils.isInventoryFull() && (autoSorterChest = this.pickPullChest()) != null) {
         this.targetChest = autoSorterChest;
         return AutoSorterState.PULLING;
      } else {
         AutoSorterChestGroup autoSorterChestGroup;
         if ((autoSorterChestGroup = this.pickPutChest()) != null) {
            this.targetChest = autoSorterChestGroup;
            return AutoSorterState.PUTTING;
         } else {
            RusherHackClient.rusherHackClient.getNotificationManager().send(NotificationType.INFO, "AutoSorter finished");
            this.active.setValue(false);
            return AutoSorterState.IDLING;
         }
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue()) {
         PoseStack pose = event.getMatrixStack();
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(pose);
         Iterator it;
         Iterator it2 = it = this.autoSorterChestSet.iterator();

         while (it2.hasNext()) {
            AutoSorterChest autoSorterChest = (AutoSorterChest)it.next();
            it2 = it;
            autoSorterChest.renderBox(renderer);
         }

         Iterator it3;
         it2 = it3 = this.autoSorterChestGroupSet.iterator();

         while (it2.hasNext()) {
            AutoSorterChestGroup autoSorterChestGroup = (AutoSorterChestGroup)it3.next();
            it2 = it3;
            autoSorterChestGroup.renderBox(renderer);
         }

         renderer.end();
         Iterator it4;
         it2 = it4 = this.autoSorterChestSet.iterator();

         while (it2.hasNext()) {
            AutoSorterChest autoSorterChest2 = (AutoSorterChest)it4.next();
            it2 = it4;
            autoSorterChest2.renderItems(pose);
         }

         Iterator it5;
         it2 = it5 = this.autoSorterChestGroupSet.iterator();

         while (it2.hasNext()) {
            AutoSorterChestGroup autoSorterChestGroup2 = (AutoSorterChestGroup)it5.next();
            it2 = it5;
            autoSorterChestGroup2.renderItems(pose);
         }

         AutoSorterChest.flushRenderedItems();
      }
   }

   @Override
   public void onEnable() {
      this.autoSorterChestSet.clear();
      this.autoSorterChestGroupSet.clear();
   }

   private AutoSorterChest findPutChest(BlockPos pos) {
      Iterator it = this.autoSorterChestGroupSet.iterator();

      while (it.hasNext()) {
         AutoSorterChest autoSorterChest;
         if ((autoSorterChest = (AutoSorterChest)it.next()).containsBlockPos(pos)) {
            return autoSorterChest;
         }
      }

      return null;
   }

   @Subscribe(stage = Stage.PRE)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if ((Boolean)this.active.getValue()) {
         if (this.chestOpenCooldown > 0) {
            this.chestOpenCooldown--;
         } else if (this.targetChest != null) {
            BlockPos pos = null;
            Rotation rotation = null;
            BlockPos[] positions;
            int n = (positions = this.targetChest.getBlockPositions()).length;
            int n2;
            int n3 = n2 = 0;
            BlockPos pos2;

            while (true) {
               if (n3 >= n) {
                  pos2 = pos;
                  break;
               }

               BlockPos pos3 = positions[n2];
               Optional opt;
               if ((opt = RotationUtils.reachable(BaritoneAPI.getProvider().getPrimaryBaritone().getPlayerContext(), pos3)).isPresent()) {
                  pos = pos3;
                  rotation = (Rotation)opt.get();
                  pos2 = pos;
                  break;
               }

               n3 = ++n2;
            }

            if (pos2 != null && rotation != null) {
               if (!(Globals.mc.player.containerMenu instanceof InventoryMenu)) {
                  this.chestOpenCooldown = 0;
               } else {
                  Globals.mc.player.setYRot(rotation.getYaw());
                  Globals.mc.player.setXRot(rotation.getPitch());
                  if (RusherHackAPI.getRotationManager().isLookingAt(pos)) {
                     BlockHitResult hit = RusherHackAPI.getRotationManager().getLookRaycast(pos);
                     Globals.mc.gameMode.useItemOn(Globals.mc.player, InteractionHand.MAIN_HAND, hit);
                     Globals.mc.player.swing(InteractionHand.MAIN_HAND);
                     this.chestOpenCooldown = this.chestOpenDelay.getValue();
                  }
               }
            }
         }
      }
   }

   private AutoSorterChest findPullChest(BlockPos pos) {
      Iterator it = this.autoSorterChestSet.iterator();

      while (it.hasNext()) {
         AutoSorterChest autoSorterChest;
         if ((autoSorterChest = (AutoSorterChest)it.next()).containsBlockPos(pos)) {
            return autoSorterChest;
         }
      }

      return null;
   }

   public static ILogger getLogger(AutoSorter autoSorter) {
      return autoSorter.logger;
   }

   @Subscribe
   private void onScreenChange(EventScreen$Change change) {
      if (change.getTo() instanceof ContainerScreen || change.getTo() instanceof ShulkerBoxScreen) {
         this.targetChest = null;
         if (this.blockPos != null) {
            this.actionCooldown = this.chestLoadDelay.getValue();
            this.blockPos2 = this.blockPos;
            if (this.blockPos2 != null) {
               this.openChest = this.findChest(this.blockPos2);
               return;
            }
         }
      } else {
         Screen screen;
         if (this.blockPos2 != null && change.getTo() == null && (screen = change.getFrom()) instanceof AbstractContainerScreen) {
            AbstractContainerScreen abstractContainerScreen = (AbstractContainerScreen)screen;
            BlockPos pos = this.blockPos2;
            this.blockPos2 = null;
            this.openChest = null;
            Container container = null;
            AbstractContainerMenu abstractContainerMenu;
            Container container2;
            if ((abstractContainerMenu = abstractContainerScreen.getMenu()) instanceof ChestMenu) {
               ChestMenu chestMenu;
               container2 = container = (chestMenu = (ChestMenu)abstractContainerMenu).getContainer();
            } else {
               AbstractContainerMenu abstractContainerMenu2;
               if ((abstractContainerMenu2 = abstractContainerScreen.getMenu()) instanceof ShulkerBoxMenu) {
                  ShulkerBoxMenu shulkerBoxMenu;
                  container = ((IMixinShulkerBoxMenu)(shulkerBoxMenu = (ShulkerBoxMenu)abstractContainerMenu2)).getContainer();
               }

               container2 = container;
            }

            if (container2 == null) {
               return;
            }

            boolean flag = true;
            NonNullList nonNullList = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);

            for (int i = 0; i < container.getContainerSize(); i++) {
               ItemStack stack;
               if (!(stack = container.getItem(i)).isEmpty()) {
                  flag = false;
                  nonNullList.set(i, stack);
               }
            }

            AutoSorterChest autoSorterChest;
            AutoSorterChest autoSorterChest2;
            if ((autoSorterChest = this.findChest(pos)) == null && !(Boolean)this.active.getValue()) {
               switch ((AutoSorterSelection)this.selection.getValue()) {
                  case PULL:
                     autoSorterChest = new AutoSorterChest(pos, nonNullList);
                     autoSorterChest2 = autoSorterChest;
                     this.autoSorterChestSet.add(autoSorterChest);
                     break;
                  case PUT:
                     AutoSorterChestGroup autoSorterChestGroup;
                     autoSorterChest = autoSorterChestGroup = new AutoSorterChestGroup(this, pos, nonNullList);
                     autoSorterChest2 = autoSorterChest;
                     this.autoSorterChestGroupSet.add(autoSorterChestGroup);
                     break;
                  default:
                     return;
               }
            } else {
               autoSorterChest2 = autoSorterChest;
            }

            if (autoSorterChest2 == null) {
               return;
            }

            if (flag) {
               if (!(Boolean)this.active.getValue() && autoSorterChest instanceof AutoSorterChestGroup autoSorterChestGroup2) {
                  this.autoSorterChestGroupSet.remove(autoSorterChestGroup2);
               }

               this.autoSorterChestSet.remove(autoSorterChest);
               return;
            }

            autoSorterChest.setItemStackList(nonNullList);
            if (!(Boolean)this.active.getValue() && autoSorterChest instanceof AutoSorterChestGroup) {
               AutoSorterChestGroup autoSorterChestGroup3;
               (autoSorterChestGroup3 = (AutoSorterChestGroup)autoSorterChest).updateReferenceItem();
            }
         }
      }
   }

   private AutoSorterChestGroup pickPutChest() {
      AutoSorterChestGroup autoSorterChestGroup = null;
      double d = Double.MAX_VALUE;
      Profiler.get().push("autosorter.pick_put_container");
      Iterator it = this.autoSorterChestGroupSet.iterator();

      while (it.hasNext()) {
         AutoSorterChestGroup autoSorterChestGroup2 = (AutoSorterChestGroup)it.next();
         double d2;
         if ((d2 = Globals.mc.player.distanceToSqr(autoSorterChestGroup2.blockPos.getX(), autoSorterChestGroup2.blockPos.getY(), autoSorterChestGroup2.blockPos.getZ())) > d) {
         } else {
            boolean flag = InventoryUtils.findItem(autoSorterChestGroup2::matchesItem, false, false) != -1;

            if (!flag) {
            } else {
               d = d2;
               autoSorterChestGroup = autoSorterChestGroup2;
            }
         }
      }

      Profiler.get().pop();
      return autoSorterChestGroup;
   }

   public AutoSorter() {
      super("AutoSorter", "Sorts items into their appropriate chests", ModuleCategory.MISC);
      BooleanSetting setting = new BooleanSetting("Debug", false);
      this.booleanSetting = setting.setHidden(true);
      this.autoSorterChestSet = new HashSet<>();
      this.autoSorterChestGroupSet = new HashSet<>();
      this.blockPos = null;
      this.lastInteractTime = System.currentTimeMillis();
      this.lastUpdateTime = System.currentTimeMillis();
      this.lastPathTime = System.currentTimeMillis();
      this.blockPos2 = null;
      this.openChest = null;
      this.actionCooldown = 0;
      this.chestOpenCooldown = 0;
      this.autoSorterState = AutoSorterState.IDLING;
      this.targetChest = null;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "pullContainerBlocks", () -> this.autoSorterChestSet.stream().map(a -> a.blockPos).toList());
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "putContainerBlocks", () -> this.autoSorterChestGroupSet.stream().map(a2 -> a2.blockPos).toList());
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "isActive", () -> {
         boolean flag = this.isToggled() && this.autoSorterState != AutoSorterState.IDLING;

         return flag;
      });
      this.registerSettings(this.selection, this.sortMode, this.delay, this.chestOpenDelay, this.chestLoadDelay, this.active, this.render, this.autoClose, this.booleanSetting);
   }

   private AutoSorterChest findChest(BlockPos pos) {
      AutoSorterChest autoSorterChest;
      if ((autoSorterChest = this.findPullChest(pos)) == null) {
         autoSorterChest = this.findPutChest(pos);
      }

      return autoSorterChest;
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   private AutoSorterChest pickPullChest() {
      HashMap map = this.groupInventoryItems();
      AutoSorterChest autoSorterChest = null;
      double d = Double.MAX_VALUE;
      Profiler.get().push("autosorter.pick_pull_container");
      Iterator it;
      Iterator it2 = it = this.autoSorterChestSet.iterator();

      while (it2.hasNext()) {
         AutoSorterChest autoSorterChest2 = (AutoSorterChest)it.next();
         double d2;
         if ((d2 = Globals.mc.player.distanceToSqr(autoSorterChest2.blockPos.getX(), autoSorterChest2.blockPos.getY(), autoSorterChest2.blockPos.getZ())) > d) {
            it2 = it;
         } else {
            boolean flag = false;
            boolean flag2;
            Iterator it3 = this.autoSorterChestGroupSet.iterator();

            label39:
            while (true) {
               it2 = it3;

               while (true) {
                  if (it2.hasNext()) {
                     AutoSorterChestGroup autoSorterChestGroup = (AutoSorterChestGroup)it3.next();
                     if (map.containsKey(autoSorterChestGroup) && ((List)map.get(autoSorterChestGroup)).size() >= autoSorterChestGroup.getEmptySlotCount()) {
                        it2 = it3;
                        continue;
                     }

                     if (!autoSorterChest2.containsMatchingItem(autoSorterChestGroup::matchesItem)) {
                        continue label39;
                     }

                     boolean flag3;
                     flag2 = flag3 = true;
                     break;
                  }

                  flag2 = flag;
                  break;
               }

               if (!flag2) {
                  it2 = it;
               } else {
                  d = d2;
                  autoSorterChest = autoSorterChest2;
                  it2 = it;
               }
               break;
            }
         }
      }

      Profiler.get().pop();
      return autoSorterChest;
   }

   @Override
   public String getMetadata() {
      return this.active.getValue() ? this.autoSorterState.name() : "INACTIVE";
   }

   private HashMap<AutoSorterChestGroup, List<ItemStack>> groupInventoryItems() {
      HashMap<AutoSorterChestGroup, List<ItemStack>> map = new HashMap<>();
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
         if (b.isEmpty()) {
            return false;
         }

         Iterator it = this.autoSorterChestGroupSet.iterator();

         while (it.hasNext()) {
            AutoSorterChestGroup autoSorterChestGroup;
            if ((autoSorterChestGroup = (AutoSorterChestGroup)it.next()).matchesItem(b)) {
               map.computeIfAbsent(autoSorterChestGroup, a2 -> new ArrayList<>()).add(b);
               break;
            }
         }

         return false;
      };
      InventoryUtils.loopInventory(biFunction, true, false, true, false);
      return map;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      long l = 116623567936826L;
      if ((Boolean)this.booleanSetting.getValue()) {
         this.logger.info(System.currentTimeMillis() + " update head : " + this.autoSorterChestGroupSet.size() + " " + this.autoSorterChestSet.size());
      }

      if (this.blockPos != null && System.currentTimeMillis() - this.lastInteractTime > TimeUnit.SECONDS.toMillis(5L)) {
         this.blockPos = null;
      }

      if (!(Boolean)this.active.getValue()) {
         this.autoSorterState = AutoSorterState.IDLING;
         if ((Boolean)this.autoClose.getValue()
            && !(Globals.mc.player.containerMenu instanceof InventoryMenu)
            && !this.selection.getValue().equals(AutoSorterSelection.OFF)
            && this.blockPos2 != null
            && System.currentTimeMillis() - this.lastInteractTime > this.chestLoadDelay.getValue() / 2 * 50L) {
            Globals.mc.player.closeContainer();
         }
      } else if (this.actionCooldown > 0) {
         this.actionCooldown--;
      } else {
         boolean flag = InventoryUtils.isInventoryFull();
         switch (this.autoSorterState) {
            case PUTTING:
               if (!(Globals.mc.player.containerMenu instanceof InventoryMenu)) {
                  Container container = null;
                  AbstractContainerMenu abstractContainerMenu = Globals.mc.player.containerMenu;
                  Container container2;
                  if (Globals.mc.player.containerMenu instanceof ChestMenu) {
                     ChestMenu chestMenu;
                     container2 = container = (chestMenu = (ChestMenu)abstractContainerMenu).getContainer();
                  } else {
                     AbstractContainerMenu abstractContainerMenu2 = Globals.mc.player.containerMenu;
                     if (Globals.mc.player.containerMenu instanceof ShulkerBoxMenu) {
                        ShulkerBoxMenu shulkerBoxMenu;
                        container = ((IMixinShulkerBoxMenu)(shulkerBoxMenu = (ShulkerBoxMenu)abstractContainerMenu2)).getContainer();
                     }

                     container2 = container;
                  }

                  if (container2 == null) {
                     this.autoSorterState = AutoSorterState.IDLING;
                     return;
                  }

                  AutoSorterChest autoSorterChest = this.openChest;
                  if (!(this.openChest instanceof AutoSorterChestGroup)) {
                     this.autoSorterState = AutoSorterState.IDLING;
                     return;
                  }

                  AutoSorterChestGroup autoSorterChestGroup = (AutoSorterChestGroup)autoSorterChest;
                  if (!this.timer.ticksPassed(this.delay.getValue())) {
                     return;
                  }

                  boolean flag2 = true;
                  boolean flag3;
                  int n;
                  int n2 = n = 0;

                  while (true) {
                     if (n2 >= container.getContainerSize()) {
                        flag3 = flag2;
                        break;
                     }

                     if (container.getItem(n).isEmpty()) {
                        boolean flag4;
                        flag3 = flag4 = false;
                        break;
                     }

                     n2 = ++n;
                  }

                  if (!flag3) {
                     Profiler.get().push("autosorter.put_item_check");
                     int n3 = InventoryUtils.findItem(autoSorterChestGroup::matchesItem, false, false);
                     Profiler.get().pop();
                     if (n3 != -1) {
                        n3 -= 9;
                        int n4 = n3 + container.getContainerSize();
                        InventoryUtils.clickSlot(n4, true);
                        this.timer.reset();
                        return;
                     }
                  }

                  Globals.mc.player.closeContainer();
                  return;
               }

               if (this.targetChest == null) {
                  this.targetChest = this.pickPutChest();
               }

               if (this.targetChest == null) {
                  this.autoSorterState = AutoSorterState.IDLING;
                  return;
               }
               break;
            case PULLING:
               if (!(Globals.mc.player.containerMenu instanceof InventoryMenu)) {
                  if (flag) {
                     this.autoSorterState = AutoSorterState.IDLING;
                     return;
                  }

                  Container container3 = null;
                  AbstractContainerMenu abstractContainerMenu3 = Globals.mc.player.containerMenu;
                  Container container4;
                  if (Globals.mc.player.containerMenu instanceof ChestMenu) {
                     ChestMenu chestMenu2;
                     container4 = container3 = (chestMenu2 = (ChestMenu)abstractContainerMenu3).getContainer();
                  } else {
                     AbstractContainerMenu abstractContainerMenu4 = Globals.mc.player.containerMenu;
                     if (Globals.mc.player.containerMenu instanceof ShulkerBoxMenu) {
                        ShulkerBoxMenu shulkerBoxMenu2;
                        container3 = ((IMixinShulkerBoxMenu)(shulkerBoxMenu2 = (ShulkerBoxMenu)abstractContainerMenu4)).getContainer();
                     }

                     container4 = container3;
                  }

                  if (container4 == null) {
                     this.autoSorterState = AutoSorterState.IDLING;
                     return;
                  }

                  if (!this.timer.ticksPassed(this.delay.getValue())) {
                     return;
                  }

                  HashMap map = this.groupInventoryItems();

                  for (int i = 0; i < container3.getContainerSize(); i++) {
                     ItemStack stack;
                     if (!(stack = container3.getItem(i)).isEmpty()) {
                        Profiler.get().push("autosorter.pull_item_check");
                        boolean flag5 = false;
                        Iterator it = this.autoSorterChestGroupSet.iterator();

                        while (it.hasNext()) {
                           AutoSorterChestGroup autoSorterChestGroup2;
                           if ((autoSorterChestGroup2 = (AutoSorterChestGroup)it.next()).matchesItem(stack) && (!map.containsKey(autoSorterChestGroup2) || ((List)map.get(autoSorterChestGroup2)).size() < autoSorterChestGroup2.getEmptySlotCount())) {
                              flag5 = true;
                              break;
                           }
                        }

                        Profiler.get().pop();
                        if (flag5) {
                           InventoryUtils.clickSlot(i, true);
                           this.timer.reset();
                           return;
                        }
                     }
                  }

                  Globals.mc.player.closeContainer();
                  return;
               }

               if (this.targetChest == null) {
                  this.targetChest = this.pickPullChest();
               }

               if (this.targetChest == null) {
                  this.autoSorterState = AutoSorterState.IDLING;
                  return;
               }
               break;
            default:
               if (!(Globals.mc.player.containerMenu instanceof InventoryMenu)) {
                  Globals.mc.player.closeContainer();
               }

               this.autoSorterState = this.selectNextState();
         }

         if (this.targetChest == null) {
            this.autoSorterState = AutoSorterState.IDLING;
         } else {
            IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
            if (BaritonePathHelper.baritoneController.isPathing()) {
               if (!baritone.getPathingBehavior().isPathing() && System.currentTimeMillis() - this.lastPathTime > 500L) {
                  baritone.getPathingBehavior().forceCancel();
                  BlockPos pos = this.targetChest.getBlockPositions()[0];
                  GoalNear goalNear = new GoalNear(pos, 6);
                  baritone.getCustomGoalProcess().setGoalAndPath(goalNear);
                  long l2 = 1798131044123812625L ^ l;
                  this.lastPathTime = System.currentTimeMillis();
                  this.actionCooldown = 30;
               }
            } else {
               Goal goal = baritone.getCustomGoalProcess().getGoal();
               ArrayList list = new ArrayList();
               BlockPos[] positions;
               int n5 = (positions = this.targetChest.getBlockPositions()).length;

               for (int j = 0; j < n5; ) {
                  BlockPos pos2 = positions[j];
                  if (RotationUtils.reachable(baritone.getPlayerContext(), pos2).isPresent()) {
                     return;
                  }

                  AutoSorterGoal autoSorterGoal = new AutoSorterGoal(pos2, baritone.getPlayerContext());
                  j++;
                  list.add(autoSorterGoal);
               }

               if (list.isEmpty()) {
                  this.autoSorterState = AutoSorterState.IDLING;
               } else {
                  GoalComposite goalComposite = new GoalComposite((Goal[])list.toArray(new Goal[0]));
                  baritone.getCustomGoalProcess().setGoalAndPath(goalComposite);
                  this.actionCooldown = 20;
                  this.lastPathTime = System.currentTimeMillis();
               }
            }
         }
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      ServerboundUseItemOnPacket packet2;
      if ((packet = send.getPacket()) instanceof ServerboundUseItemOnPacket && (packet2 = (ServerboundUseItemOnPacket)packet).getHitResult() != null) {
         BlockPos pos = packet2.getHitResult().getBlockPos();
         if (Globals.mc.level.getBlockEntity(pos) instanceof Container) {
            this.lastInteractTime = System.currentTimeMillis();
            this.blockPos = pos;
         }
      }
   }
}
