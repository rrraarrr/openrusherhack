package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.impl.util.switchmap.AnnouncerSwitchMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Stack;
import java.util.Map.Entry;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.impl.events.game.EventUseItemFinish;
import org.rusherhack.client.impl.events.game.EventDestroyBlock;
import org.rusherhack.client.impl.events.game.EventBlockPlace;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;
import org.rusherhack.core.utils.Timer;

public final class Announcer extends ToggleableModule {
   private final NumberSetting<Double> delay = new NumberSetting<>("Delay", "Delay in seconds between messages", 5.0, 1.0, 30.0).incremental(0.5);
   private static final int TIME_SUNRISE = 23000;
   private final StringSetting sunrise = new StringSetting("Sunrise", "The sun is rising!").setNameVisible(false);
   private final StringSetting night = new StringSetting("Night", "It's getting dark outside!").setNameVisible(false);
   private final BooleanSetting drinking = new BooleanSetting("Drinking", true);
   private final StringSetting string = new StringSetting("String", "[player] just drank a [item]!").setNameVisible(false);
   private final StringSetting string2 = new StringSetting("String", "I just moved [distance] feet!").setNameVisible(false);
   private final Timer timer = new Timer();
   private final BooleanSetting clientSide = new BooleanSetting("ClientSide", "Only show the messages to you", false);
   private final BooleanSetting walking = new BooleanSetting("Walking", true);
   private static final int TIME_NOON = 6000;
   private static final int TIME_NIGHT = 14000;
   private final StringSetting string3 = new StringSetting("String", "I just placed [number] [block]!").setNameVisible(false);
   private final StringSetting string4 = new StringSetting("String", "[player] just ate a [item]!").setNameVisible(false);
   private final StringSetting midnight = new StringSetting("Midnight", "It is now midnight!").setNameVisible(false);
   private long lastActionAnnounceTime;
   private Tuple<Vec3, Long> lastWalkPos;
   private static final int TIME_SUNSET = 12000;
   private final StringSetting string5 = new StringSetting("String", "[player] just got [number] XP!").setNameVisible(false);
   private static final int TIME_MIDNIGHT = 18000;
   private final BooleanSetting time = new BooleanSetting("Time", "Announce changes of the game time", true);
   private final BooleanSetting others = new BooleanSetting("Others", "Announce other player's actions", true);
   private final Timer timer2 = new Timer();
   private final HashMap<Block, Integer> blockMap;
   private final Map<LivingEntity, Integer> livingEntityMap;
   private final BooleanSetting eating = new BooleanSetting("Eating", true);
   private final StringSetting string6 = new StringSetting("String", "I just broke [number] [block]!").setNameVisible(false);
   private final HashMap<Block, Integer> blockMap2;
   private final StringSetting noon = new StringSetting("Noon", "It is now noon!").setNameVisible(false);
   private final BooleanSetting place = new BooleanSetting("Place", true);
   private final BooleanSetting pickup = new BooleanSetting("Pickup", true);
   private final BooleanSetting xP = new BooleanSetting("XP", true);
   private final StringSetting string7 = new StringSetting("String", "[player] just picked up [number] [item]!").setNameVisible(false);
   private final BooleanSetting breakSetting = new BooleanSetting("Break", true);
   private final Stack<String> messageQueue;
   private final StringSetting sunset = new StringSetting("Sunset", "The sun is setting!").setNameVisible(false);
   private final StringSetting day = new StringSetting("Day", "It's a nice day outside!").setNameVisible(false);
   private static final long j = 24000L;

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.timer.reset();
      this.messageQueue.clear();
      this.lastWalkPos = null;
   }

   public Announcer() {
      super("Announcer", "Announces what you are doing in chat", ModuleCategory.CHAT);
      this.lastActionAnnounceTime = 0L;
      this.messageQueue = new Stack<>();
      this.lastWalkPos = null;
      this.livingEntityMap = Collections.synchronizedMap(new LinkedHashMap<>());
      this.blockMap = new HashMap<>();
      this.blockMap2 = new HashMap<>();
      this.walking.addSubSettings(new Setting[]{this.string2});
      this.breakSetting.addSubSettings(new Setting[]{this.string6});
      this.place.addSubSettings(new Setting[]{this.string3});
      this.pickup.addSubSettings(new Setting[]{this.string7});
      this.xP.addSubSettings(new Setting[]{this.string5});
      this.eating.addSubSettings(new Setting[]{this.string4});
      this.drinking.addSubSettings(new Setting[]{this.string});
      this.time.addSubSettings(this.day, this.noon, this.sunset, this.night, this.midnight, this.sunrise);
      this.registerSettings(this.clientSide, this.others, this.delay, this.walking, this.breakSetting, this.place, this.pickup, this.xP, this.eating, this.drinking, this.time);
   }

   @Subscribe
   private void onItemPickupPacket(EventPacket$Receive receive) {
      if ((Boolean)this.xP.getValue() && (Boolean)this.pickup.getValue()) {
         Packet packet;
         if ((packet = receive.getPacket()) instanceof ClientboundTakeItemEntityPacket) {
            ClientboundTakeItemEntityPacket packet2 = (ClientboundTakeItemEntityPacket)packet;
            Entity entity;
            if (!((entity = Globals.mc.level.getEntity(packet2.getPlayerId())) instanceof Player)
               || !entity.equals(Globals.mc.player) && !(Boolean)this.others.getValue()) {
               return;
            }

            String str = entity.equals(Globals.mc.player) ? "I" : entity.getName().getString();
            Entity entity2;
            if ((entity2 = Globals.mc.level.getEntity(packet2.getItemId())) instanceof ExperienceOrb && (Boolean)this.xP.getValue()) {
               this.livingEntityMap.put((LivingEntity)entity, this.livingEntityMap.getOrDefault(entity, 0) + ((ExperienceOrb)entity2).getValue());
               return;
            }

            if (entity2 instanceof ItemEntity && (Boolean)this.pickup.getValue()) {
               String str2 = ((String)this.string7.getValue())
                  .replace("[player]", str)
                  .replace("[number]", String.valueOf(((ItemEntity)entity2).getItem().getCount()))
                  .replace("[item]", ((ItemEntity)entity2).getItem().getHoverName().getString());
               this.queueMessage(str2, true);
            }
         }
      }
   }

   @Subscribe
   private void onUseItemFinish(EventUseItemFinish event) {
      if ((Boolean)this.eating.getValue() || (Boolean)this.drinking.getValue()) {
         LivingEntity living;
         if ((living = event.getLivingEntity()).equals(Globals.mc.player) || (Boolean)this.others.getValue()) {
            String str = living.equals(Globals.mc.player) ? "I" : living.getName().getString();
            ItemStack stack = event.getItemStack();
            switch (AnnouncerSwitchMap.ints[stack.getUseAnimation().ordinal()]) {
               case 1:
                  if ((Boolean)this.eating.getValue()) {
                     String str2 = ((String)this.string4.getValue()).replace("[player]", str).replace("[item]", stack.getHoverName().getString());
                     this.queueMessage(str2, true);
                     return;
                  }
                  break;
               case 2:
                  if ((Boolean)this.drinking.getValue()) {
                     String str3 = ((String)this.string.getValue()).replace("[player]", str).replace("[item]", stack.getHoverName().getString());
                     this.queueMessage(str3, true);
                  }
            }
         }
      }
   }

   private void queueMessage(String str, boolean flag) {
      if (flag) {
         this.messageQueue.push(str);
      } else {
         this.messageQueue.add(str);
      }
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      Announcer announcer;
      label88: {
         if ((Boolean)this.walking.getValue()) {
            if (this.lastWalkPos == null) {
               announcer = this;
               this.lastWalkPos = new Tuple<>(Globals.mc.player.position(), System.currentTimeMillis());
               break label88;
            }

            if (System.currentTimeMillis() - this.lastWalkPos.getB() >= this.delay.getValue() * 1000.0) {
               int n;
               Vec3 vec;
               if ((n = (int)(vec = Globals.mc.player.position()).distanceTo(this.lastWalkPos.getA())) > 2) {
                  this.queueMessage(((String)this.string2.getValue()).replace("[distance]", String.valueOf(n)), false);
                  announcer = this;
                  this.lastWalkPos = new Tuple<>(vec, System.currentTimeMillis());
                  break label88;
               }

               this.lastWalkPos = new Tuple<>(this.lastWalkPos.getA(), System.currentTimeMillis());
            }
         }

         announcer = this;
      }

      label79: {
         if ((Boolean)announcer.time.getValue()) {
            switch ((int)(Globals.mc.level.getDayTime() % j)) {
               case 0:
                  this.queueMessage((String)this.day.getValue(), false);
                  announcer = this;
                  break label79;
               case 6000:
                  this.queueMessage((String)this.noon.getValue(), false);
                  announcer = this;
                  break label79;
               case 12000:
                  this.queueMessage((String)this.sunset.getValue(), false);
                  announcer = this;
                  break label79;
               case 14000:
                  this.queueMessage((String)this.night.getValue(), false);
                  announcer = this;
                  break label79;
               case 18000:
                  this.queueMessage((String)this.midnight.getValue(), false);
                  announcer = this;
                  break label79;
               case 23000:
                  this.queueMessage((String)this.sunrise.getValue(), false);
            }
         }

         announcer = this;
      }

      if ((Boolean)announcer.xP.getValue() && this.timer2.passed(3000.0)) {
         Iterator it;
         if ((it = this.livingEntityMap.entrySet().iterator()).hasNext()) {
            LivingEntity living;
            Entry entry;
            String str = (living = (LivingEntity)(entry = (Entry)it.next()).getKey()).equals(Globals.mc.player) ? "I" : living.getName().getString();
            int n2 = (Integer)entry.getValue();
            String str2 = ((String)this.string5.getValue()).replace("[player]", str).replace("[number]", String.valueOf(n2));
            this.queueMessage(str2, true);
            it.remove();
         }

         this.timer2.reset();
      }

      if (!(System.currentTimeMillis() - this.lastActionAnnounceTime < this.delay.getValue() * 1000.0)) {
         if ((Boolean)this.place.getValue() && !this.blockMap2.isEmpty()) {
            Block block = null;
            int n3 = 0;
            Iterator it2 = this.blockMap2.entrySet().iterator();

            while (it2.hasNext()) {
               Entry entry2;
               Block block2 = (Block)(entry2 = (Entry)it2.next()).getKey();
               int n4;
               if ((n4 = (Integer)entry2.getValue()) > n3) {
                  block = block2;
                  n3 = n4;
               }
            }

            String str3 = ((String)this.string3.getValue()).replace("[block]", block.getName().getString()).replace("[number]", String.valueOf(n3));
            this.queueMessage(str3, true);
            this.blockMap2.remove(block);
         }

         if ((Boolean)this.breakSetting.getValue() && !this.blockMap.isEmpty()) {
            Block block3 = null;
            int n5 = 0;
            Iterator it3 = this.blockMap.entrySet().iterator();

            while (it3.hasNext()) {
               Entry entry3;
               Block block4 = (Block)(entry3 = (Entry)it3.next()).getKey();
               int n6;
               if ((n6 = (Integer)entry3.getValue()) > n5) {
                  block3 = block4;
                  n5 = n6;
               }
            }

            String str4 = ((String)this.string6.getValue()).replace("[block]", block3.getName().getString()).replace("[number]", String.valueOf(n5));
            this.queueMessage(str4, true);
            this.blockMap.remove(block3);
         }

         this.lastActionAnnounceTime = System.currentTimeMillis();
      }
   }

   @Subscribe
   private void onBlockPlace(EventBlockPlace event) {
      if ((Boolean)this.place.getValue()) {
         Block block;
         if ((block = event.getBlockState().getBlock()) instanceof AirBlock) {
         }

         HashMap map = this.blockMap2;
         int n = this.blockMap2.getOrDefault(block, 0);
         map.put(block, n + 1);
      }
   }

   @Subscribe
   private void onDestroyBlock(EventDestroyBlock event) {
      if ((Boolean)this.breakSetting.getValue()) {
         Block block;
         if ((block = Globals.mc.level.getBlockState(event.getBlockPos()).getBlock()) instanceof AirBlock) {
         }

         HashMap map = this.blockMap;
         int n = this.blockMap.getOrDefault(block, 0);
         map.put(block, n + 1);
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.timer.passed(this.delay.getValue() * 1000.0) && !this.messageQueue.empty()) {
         String str = this.messageQueue.pop();
         Announcer announcer;
         if ((Boolean)this.clientSide.getValue()) {
            announcer = this;
            ChatUtils.print(str);
         } else {
            Globals.mc.player.connection.sendChat(str);
            announcer = this;
         }

         announcer.timer.reset();
         this.messageQueue.clear();
      }
   }
}
