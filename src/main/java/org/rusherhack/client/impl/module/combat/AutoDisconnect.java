package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.gui.component.AutoDisconnectTriggerGroup;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.util.AutoDisconnectListener;
import org.rusherhack.client.impl.command.AutoDisconnectCommand;
import org.rusherhack.client.impl.module.misc.AutoReconnect;

import net.minecraft.world.item.ItemStack;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.FakePlayerEntity;
import org.rusherhack.client.ExplosionDamageHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.events.game.EventPlayerRespawn;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class AutoDisconnect extends ToggleableModule {
   private final BooleanSetting fireworks = new BooleanSetting("Fireworks", "Log when fireworks run low", false);
   private final BooleanSetting yLevel = new BooleanSetting("YLevel", false);
   private final BooleanSetting thundering = new BooleanSetting("Thundering", false);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 6.0F, 0.0F, 20.0F);
   private final BooleanSetting health = new BooleanSetting("Health", true);
   public final BooleanSetting tNTMinecarts = new BooleanSetting("TNTMinecarts", false);
   private final BooleanSetting elytra = new BooleanSetting("Elytra", false);
   private final NumberSetting<Integer> thresholdSetting = new NumberSetting<>("Threshold", "Number of totems that must be in inventory", 1, 0, 36);
   private final NumberSetting<Float> range2 = new NumberSetting<>("Range", 500.0F, 0.0F, 1000.0F);
   private double lastYLevel;
   private final BooleanSetting durability = new BooleanSetting("Durability", "Log when all elytras in inventory run low", false);
   public final BooleanSetting enemies = new BooleanSetting("Enemies", false);
   private final BooleanSetting lethalCrystal = new BooleanSetting("LethalCrystal", true);
   private final NumberSetting<Integer> level = new NumberSetting<>("Level", "Log when going above value", 320, 320, 1000);
   private final BooleanSetting autoToggle = new BooleanSetting("AutoToggle", "Disable after disconnecting", true);
   private final BooleanSetting disableOnProxy = new BooleanSetting("DisableOnProxy", false);
   private final BooleanSetting totemCheck = new BooleanSetting("TotemCheck", "Don't disconnect if holding totem", false);
   public double targetZ;
   private final BooleanSetting ceiling = new BooleanSetting("Ceiling", false);
   private final BooleanSetting portal = new BooleanSetting("Portal", "Disconnect before entering a portal", false);
   public final BooleanSetting wardens = new BooleanSetting("Wardens", false);
   private final NumberSetting<Integer> level2 = new NumberSetting<>("Level", "Log when going below value", -128, 0, 320);
   private final BooleanSetting totemCheck2 = new BooleanSetting("TotemCheck", "Don't disconnect if holding totem", true);
   public static AutoDisconnect INSTANCE;
   private final NumberSetting<Integer> threshold = new NumberSetting<>("Threshold", 0, 0, 64);
   private final NumberSetting<Integer> threshold2;
   private String pendingReason;
   private final NumberSetting<Float> amount = new NumberSetting<>("Amount", 6.0F, 0.0F, 19.0F);
   public final BooleanSetting illegalDisconnect = new BooleanSetting("IllegalDisconnect", "Disconnects by kicking the player from the server", false);
   private final SimpleDateFormat simpleDateFormat;
   private final BooleanSetting totemPop = new BooleanSetting("TotemPop", false);
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final BooleanSetting logCoords = new BooleanSetting("LogCoords", "Logs the coordinates you disconnected at", false);
   public double targetX;
   private final BooleanSetting timestamp = new BooleanSetting("Timestamp", "Adds a timestamp to the disconnect screen", true);
   public final BooleanSetting stopAutoRC = new BooleanSetting("StopAutoRC", "Disable AutoReconnect", false);
   private final BooleanSetting coordinates = new BooleanSetting("Coordinates", false);
   private final DecimalFormat decimalFormat;
   public final BooleanSetting alwaysOn = new BooleanSetting("AlwaysOn", false);
   public boolean disconnecting;

   public void sendIllegalDisconnect() {
      if (!(Boolean)this.disableOnProxy.getValue() || Globals.mc.getUser().getName().equals(Globals.mc.getConnection().getLocalGameProfile().name())) {
         Globals.mc.player.connection.sendChat(String.valueOf('\u0000'));
         Globals.mc.player.connection.send(new ServerboundSetCarriedItemPacket(10));
         Globals.mc.player.connection.getConnection().tick();
      }
   }

   private boolean isSpectator() {
      if (!Globals.mc.player.isSpectator() && Globals.mc.gameMode.getPlayerMode() != GameType.SPECTATOR) {
         return false;
      }

      return true;
   }

   private void disconnect(String str) {
      Object obj = null;
      if (this.disconnecting) {
      }

      this.disconnecting = true;
      BlockPos pos = Globals.mc.player.blockPosition();
      String str2 = this.timestamp.getValue() ? "\n" + this.simpleDateFormat.format(new Date()) : "";
      String str3;
      MutableComponent component = Component.literal("[rusherhack] " + (str3 = "AutoDisconnect has disconnected you because " + str + str2));
      AutoDisconnect autoDisconnect;
      if (Globals.mc.isLocalServer()) {
         Globals.mc.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
         Globals.mc.clearClientLevel(new GenericMessageScreen(component));
         Globals.mc.setScreen(new TitleScreen());
         autoDisconnect = this;
      } else {
         label50: {
            if ((Boolean)this.illegalDisconnect.getValue()) {
               this.sendIllegalDisconnect();
            }

            try {
               Globals.mc.player.connection.getConnection().disconnect(component);
            } catch (Exception e2) {
               Globals.mc
                  .setScreen(new DisconnectedScreen(new JoinMultiplayerScreen(new TitleScreen()), Component.literal("[rusherhack] AutoDisconnect"), component));
               autoDisconnect = this;
               break label50;
            }

            autoDisconnect = this;
         }
      }

      autoDisconnect.sendNotification(NotificationType.DEBUG, str3);
      boolean flag = (Boolean)this.logCoords.getValue();
      if (obj == null) {
         if (flag) {
            ILogger logger = this.getLogger();
            Object[] args = new Object[]{pos.getX(), null, null};
            args[1] = pos.getY();
            args[2] = pos.getZ();
            logger.info(String.format("AutoDisconnected at X %s Y %s Z %s", args));
         }

         flag = (Boolean)this.autoToggle.getValue();
      }

      if (obj == null) {
         if (flag) {
            this.toggle();
            this.targetX = this.targetZ = -1.0;
         }

         flag = (Boolean)this.stopAutoRC.getValue();
      }

      if (flag) {
         AutoReconnect.INSTANCE.setToggled(false);
      }
   }

   public AutoDisconnect() {
      super("AutoDisconnect", "Automatically logs you out when you have low health", ModuleCategory.COMBAT);
      Integer n = 5;
      this.threshold2 = new NumberSetting<>("Threshold", n, 1, 99);
      AutoDisconnectTriggerGroup autoDisconnectTriggerGroup = new AutoDisconnectTriggerGroup(this, "Proximity", "");
      this.collapsibleSettingGroup = autoDisconnectTriggerGroup.withPlayers(false, false, true, false, false).withHostiles(false).withNeutrals(false).withPassives(false, false).withEndCrystals(false);
      this.simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a");
      this.decimalFormat = new DecimalFormat("#.#");
      this.targetX = -1.0;
      this.targetZ = -1.0;
      this.lastYLevel = 65.0;
      this.pendingReason = null;
      INSTANCE = this;
      this.health.addSubSettings(this.amount, this.totemCheck2);
      this.totemCheck2.addSubSettings(new Setting[]{this.thresholdSetting});
      this.collapsibleSettingGroup.addSubSettings(this.portal, this.tNTMinecarts, this.range, this.coordinates);
      this.collapsibleSettingGroup.getPlayers().addSubSettings(this.enemies);
      this.collapsibleSettingGroup.getHostiles().addSubSettings(this.wardens);
      this.coordinates.addSubSettings(new Setting[]{this.range2});
      this.yLevel.addSubSettings(this.level2, this.ceiling);
      this.ceiling.addSubSettings(new Setting[]{this.level});
      this.lethalCrystal.addSubSettings(new Setting[]{this.totemCheck});
      this.elytra.addSubSettings(this.durability, this.fireworks);
      this.durability.addSubSettings(new Setting[]{this.threshold2});
      this.fireworks.addSubSettings(new Setting[]{this.threshold});
      this.illegalDisconnect.addSubSettings(this.alwaysOn, this.disableOnProxy);
      this.registerSettings(this.autoToggle, this.illegalDisconnect, this.stopAutoRC, this.timestamp, this.logCoords, this.health, this.totemPop, this.lethalCrystal, this.thundering, this.yLevel, this.elytra, this.collapsibleSettingGroup);
      RusherHackAPI.getEventBus().subscribe(new AutoDisconnectListener(this));
   }

   public ModuleCommand createAutoDisconnectCommand() {
      return new AutoDisconnectCommand(this, this);
   }

   @Subscribe(stage = Stage.POST, priority = -900)
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.player != null && Globals.mc.level != null) {
         if (!this.isSpectator()) {
            this.disconnecting = false;
            if (this.pendingReason != null) {
               this.disconnect(this.pendingReason);
               this.pendingReason = null;
            } else {
               this.checkHealth(Globals.mc.player.getHealth());
               if ((Boolean)this.coordinates.getValue() && (this.targetX != -1.0 || this.targetZ != -1.0)) {
                  if (this.targetX == -1.0) {
                     this.targetX = Globals.mc.player.getX();
                  }

                  if (this.targetZ == -1.0) {
                     this.targetZ = Globals.mc.player.getZ();
                  }

                  if (RotationHelper.distanceToPlayer(new Vec3(this.targetX, Globals.mc.player.getY(), this.targetZ)) <= this.range2.getValue()) {
                     this.disconnect("you are in range of your coordinates");
                     return;
                  }
               }

               if ((Boolean)this.thundering.getValue() && WorldUtils.isThundering()) {
                  this.disconnect("it has started to thunder");
               }

               if ((Boolean)this.yLevel.getValue() && (int)Globals.mc.player.getY() < this.level2.getValue()) {
                  if (Globals.mc.player.getY() < this.lastYLevel) {
                     Object[] args = new Object[]{this.level2.getValue(), null};
                     args[1] = (int)Globals.mc.player.getY();
                     this.disconnect(String.format("you went below Y level %s (%s)", args));
                     return;
                  }

                  this.lastYLevel = Globals.mc.player.getY();
               }

               if ((Boolean)this.yLevel.getValue() && (Boolean)this.ceiling.getValue() && (int)Globals.mc.player.getY() > this.level.getValue()) {
                  if (Globals.mc.player.getY() > this.lastYLevel) {
                     Object[] args2 = new Object[]{this.level.getValue(), null};
                     args2[1] = (int)Globals.mc.player.getY();
                     this.disconnect(String.format("you went above Y level %s (%s)", args2));
                     return;
                  }

                  this.lastYLevel = Globals.mc.player.getY();
               }

               if ((Boolean)this.elytra.getValue()) {
                  if ((Boolean)this.durability.getValue()) {
                     if (InventoryUtils.getItemCount(Items.ELYTRA, false, true) > 0) {
                        Predicate<ItemStack> predicate;
                        Predicate<ItemStack> predicate2 = predicate = a2 -> {
                           if (a2 != null && a2.is(Items.ELYTRA)) {
                              if ((int)(ItemUtils.getDurability(a2) * 100.0F) > this.threshold2.getValue()) {
                                 return true;
                              } else {
                                 return false;
                              }
                           } else {
                              return false;
                           }
                        };
                        if (InventoryUtils.findItem(predicate2, false, true) == -1 && !predicate.test(Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST))) {
                           this.disconnect("all your elytras are below the durability threshold");
                           return;
                        }
                     }
                  }

                  if ((Boolean)this.fireworks.getValue()) {
                     if (InventoryUtils.getItemCount(Items.FIREWORK_ROCKET, false, true) <= this.threshold.getValue()) {
                        this.disconnect("you went below the firework threshold");
                        return;
                     }
                  }
               }

               if ((Boolean)this.portal.getValue()) {
                  BlockPos pos = Globals.mc.player.blockPosition();
                  if (!Globals.mc.level.getBlockState(pos).is(Blocks.NETHER_PORTAL) && !Globals.mc.level.getBlockState(pos.above()).is(Blocks.NETHER_PORTAL)) {
                  } else {
                  }

                  boolean flag = !WorldUtils.getSphere(pos, 1.0F, a3 -> Globals.mc.level.getBlockState(a3).is(Blocks.NETHER_PORTAL)).isEmpty();

                  if (flag) {
                     this.disconnect("you are near a nether portal");
                     return;
                  }
               }

               Iterator it = WorldUtils.getEntities().iterator();

               label121:
               while (true) {
                  for (Iterator it2 = it; it2.hasNext(); it2 = it) {
                     Entity entity = (Entity)it.next();
                     if ((Boolean)this.lethalCrystal.getValue() && entity instanceof EndCrystal) {
                        EndCrystal endCrystal;
                        EndCrystal endCrystal2 = endCrystal = (EndCrystal)entity;
                        if (ExplosionDamageHelper.calculateCrystalDamage(endCrystal2, Globals.mc.player, true, 0) >= Globals.mc.player.getHealth() + Globals.mc.player.getAbsorptionAmount()) {
                           if ((Boolean)this.totemCheck.getValue() && Globals.mc.player.isHolding(Items.TOTEM_OF_UNDYING)) {
                              return;
                           }

                           this.disconnect("a potentially lethal crystal is in range");
                           return;
                        }
                     }

                     if (!this.collapsibleSettingGroup.matches(entity)) {
                        continue label121;
                     }

                     if (!(entity instanceof FakePlayerEntity)) {
                        if (Globals.mc.player.distanceTo(entity) <= this.range.getValue() && entity.isAlive()) {
                           String str = entity instanceof Player ? ((Player)entity).getDisplayName().getString() : EntityUtils.getNameForEntity(entity);
                           this.disconnect(str + " is in range");
                           return;
                        }
                        continue label121;
                     }
                  }

                  return;
               }
            }
         }
      }
   }

   private void checkHealth(float f) {
      if ((Boolean)this.health.getValue() && !(f > this.amount.getValue()) && !(f <= 0.0F) && !(Globals.mc.screen instanceof DeathScreen)) {
         if ((Boolean)this.totemCheck2.getValue()) {
            int n = InventoryUtils.getItemCount(Items.TOTEM_OF_UNDYING, false, true);
            if (Globals.mc.player.isHolding(Items.TOTEM_OF_UNDYING) && n >= this.thresholdSetting.getValue()) {
               return;
            }
         }

         this.disconnect("you only have " + this.decimalFormat.format(f) + " health left");
      }
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.lastYLevel = 65.0;
   }

   private void scheduleDisconnect(String str) {
      this.pendingReason = str;
   }

   @Override
   public void onEnable() {
      this.lastYLevel = 65.0;
   }

   @Override
   public String getMetadata() {
      return String.valueOf(this.amount.getValue());
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSetHealthPacket) {
         ClientboundSetHealthPacket packet2 = (ClientboundSetHealthPacket)packet;
         if (!this.isSpectator()) {
            this.checkHealth(packet2.getHealth());
         }
      } else {
         if (receive.getPacket() instanceof ClientboundDisconnectPacket) {
            this.disconnecting = true;
         }
      }
   }

   @Subscribe
   private void onPlayerRespawn(EventPlayerRespawn event) {
      if (!this.isSpectator()) {
         if (event.getPlayer().equals(Globals.mc.player) && (Boolean)this.totemPop.getValue()) {
            this.scheduleDisconnect("you have popped a totem");
         }
      }
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.createAutoDisconnectCommand(); }
}
