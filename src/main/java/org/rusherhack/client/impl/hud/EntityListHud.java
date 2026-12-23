package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.config.EntityTypeListConfig;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.setting.EntityListColorSetting;
import org.rusherhack.client.impl.util.EntityListEntityEntry;
import org.rusherhack.client.impl.util.EntityListItemEntry;
import org.rusherhack.client.impl.util.EntityListTypeEntry;
import org.rusherhack.client.impl.util.EntityTypeEntry;
import org.rusherhack.client.impl.util.enums.EntityListFilterMode;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.awt.Color;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.setting.EntityTypeListSetting;
import org.rusherhack.client.api.setting.ItemListSetting;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.api.utils.registry.ItemRegistry;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.Setting;

public final class EntityListHud extends ListHudElement {
   private final BooleanSetting items = new BooleanSetting("Items", true);
   private final BooleanSetting combineAllItems = new BooleanSetting("CombineAllItems", "Combines all items into one group", false).onChange(() -> { boolean flag = true; this.markDirty(true); });
   private final EnumSetting<EntityListHudMode> mode = new EnumSetting<>("Mode", EntityListHudMode.TARGETS).onChange(() -> {
      this.markDirty(true);
   });
   public final BooleanSetting pops = new BooleanSetting("Pops", false).setVisibility(() -> !(Boolean)this.compact.getValue());
   private final EnumSetting<EntityListHudSortMode> sortMode = new EnumSetting<>("SortMode", EntityListHudSortMode.LEXICOGRAPHICAL).onChange(this::resort);
   private final HashMap<EntityType<?>, EntityListTypeEntry> entityTypeMap;
   private final HashMap<Item, EntityListItemEntry> itemEntries;
   private final ListSetting<Item> itemBlacklist;
   private final ListSetting<Item> itemWhitelist;
   public final HashSet<Entity> entitySet;
   public final BooleanSetting distance = new BooleanSetting("Distance", true);
   private final ListSetting<EntityType<?>> blacklist;
   private final BooleanSetting compact = new BooleanSetting("Compact", "Group entities of the same type together", true).onChange(() -> { boolean flag2 = true; this.markDirty(true); });
   private final BooleanSetting combinePlayers = new BooleanSetting("CombinePlayers", false).onChange(() -> { boolean flag3 = true; this.markDirty(true); });
   private final ListSetting<EntityType<?>> whitelist;
   private final Queue<Entity> entityQueue;
   private boolean dirty;
   public final BooleanSetting metadata = new BooleanSetting("Metadata", true);
   public final BooleanSetting health = new BooleanSetting("Health", false).setVisibility(() -> !(Boolean)this.compact.getValue());
   private final EnumSetting<EntityListFilterMode> mode2 = new EnumSetting<>("Mode", EntityListFilterMode.ALL).onChange(() -> { boolean flag4 = true; this.markDirty(true); });
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final Int2ObjectMap<EntityListEntityEntry> entityEntries;
   public final BooleanSetting ping = new BooleanSetting("Ping", false).setVisibility(() -> !(Boolean)this.compact.getValue());
   public final ColorSetting colorSetting;
   public final BooleanSetting count = new BooleanSetting("Count", "Count for how many items there are in the group", true);

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      Entity entity = remove.getEntity();
      if (!this.entityQueue.remove(entity)) {
         ;
      }
   }

   private void addEntityEntry(Entity entity) {
      if ((Boolean)this.compact.getValue()) {
         if (entity instanceof ItemEntity itemEntity && !(Boolean)this.combineAllItems.getValue()) {
            Item item = itemEntity.getItem().getItem();
            EntityListItemEntry entityListItemEntry;
            if ((entityListItemEntry = this.itemEntries.get(item)) == null || entityListItemEntry.entityList.isEmpty()) {
               entityListItemEntry = new EntityListItemEntry(this, item);
               this.members.add(entityListItemEntry);
               this.itemEntries.put(item, entityListItemEntry);
            }

            entityListItemEntry.entityList.add(entity);
            return;
         }

         if (!(entity instanceof Player) || (Boolean)this.combinePlayers.getValue()) {
            EntityListTypeEntry entityListTypeEntry;
            if ((entityListTypeEntry = this.entityTypeMap.get(entity.getType())) == null || entityListTypeEntry.entityList.isEmpty()) {
               entityListTypeEntry = new EntityListTypeEntry(this, entity.getType());
               this.members.add(entityListTypeEntry);
               this.entityTypeMap.put(entity.getType(), entityListTypeEntry);
            }

            entityListTypeEntry.entityList.add(entity);
            return;
         }
      }

      EntityListEntityEntry entityListEntityEntry = new EntityListEntityEntry(this, entity);
      this.entityEntries.put(entity.getId(), entityListEntityEntry);
      this.members.add(entityListEntityEntry);
   }

   public static ColorSetting getColorSetting(EntityListHud entityListHud) {
      return entityListHud.color;
   }

   private boolean shouldTrackEntity(Entity entity) {
      if (entity != null && !(entity instanceof LocalPlayer)) {
         LivingEntity living;
         if (entity instanceof LivingEntity && (living = (LivingEntity)entity).isDeadOrDying()) {
            return false;
         }

         if (entity instanceof ItemEntity itemEntity && (Boolean)this.items.getValue()) {
            Item item = itemEntity.getItem().getItem();
            if (this.mode2.getValue().equals(EntityListFilterMode.WHITELIST) && !this.itemWhitelist.contains(item)) {
               return false;
            }

            if (this.mode2.getValue().equals(EntityListFilterMode.BLACKLIST) && this.itemBlacklist.contains(item)) {
               return false;
            }

            return true;
         } else {
            switch ((EntityListHudMode)this.mode.getValue()) {
               case TARGETS:
                  return this.collapsibleSettingGroup.matches(entity);
               case WHITELIST:
                  return this.whitelist.contains(entity.getType());
               case BLACKLIST:
                  if (!this.blacklist.contains(entity.getType())) {
                     return true;
                  }

                  return false;
               default:
                  throw new MatchException(null, null);
            }
         }
      } else {
         return false;
      }
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.markDirty(true);
   }

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      Entity entity = add.getEntity();
      RusherHackAPI.schedule(() -> {
         if (this.shouldTrackEntity(entity)) {
            this.entityQueue.add(entity);
         }
      });
   }

   public EntityListHud() {
      super("EntityList", false);
      CollapsibleSettingGroup collapsibleSettingGroup2 = new CollapsibleSettingGroup("Targets", "Select the types of entities to add");
      collapsibleSettingGroup2 = collapsibleSettingGroup2.withPlayers(true, false, false, false, false);
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withPassives(true, false)
         .withVehicles(false)
         .withEndCrystals(false)
         .withOthers(false)
         .setVisibilityGroup(() -> this.mode.getValue().equals(EntityListHudMode.TARGETS))
         .onChangeGroup(() -> {
            this.markDirty(true);
         });
      this.whitelist = new EntityTypeListSetting("Whitelist").setVisibility(() -> this.mode.getValue().equals(EntityListHudMode.WHITELIST)).onChange(a -> {
         this.markDirty(true);
      });
      EntityType[] entityTypes = new EntityType[]{EntityType.BLOCK_DISPLAY, null, null};
      entityTypes[1] = EntityType.ITEM_DISPLAY;
      entityTypes[2] = EntityType.TEXT_DISPLAY;
      this.blacklist = new EntityTypeListSetting("Blacklist", entityTypes).setVisibility(() -> this.mode.getValue().equals(EntityListHudMode.BLACKLIST)).onChange(a2 -> {
         this.markDirty(true);
      });
      this.itemWhitelist = new ItemListSetting("Item Whitelist", ItemRegistry.getItems("shulkers"))
         .setVisibility(() -> this.mode2.getValue().equals(EntityListFilterMode.WHITELIST))
         .onChange(a3 -> {
            this.markDirty(true);
         });
      this.itemBlacklist = new ItemListSetting("Item Blacklist").setVisibility(() -> this.mode2.getValue().equals(EntityListFilterMode.BLACKLIST)).onChange(a4 -> {
         this.markDirty(true);
      });
      this.colorSetting = new EntityListColorSetting(this, "Color", new Color(255, 255, 255)).setVisibility(() -> !RusherHackAPI.getHudManager().isThemeColorSynced()).setAlphaAllowed(false);
      this.entityTypeMap = new HashMap<>();
      this.itemEntries = new HashMap<>();
      this.entityEntries = new Int2ObjectOpenHashMap();
      this.entitySet = new HashSet<>();
      this.entityQueue = new ConcurrentLinkedQueue<>();
      this.dirty = false;
      this.setDescription("Lists the entities in the render distance");
      super.colorMode.setVisibility(() -> {
         return true;
      });
      this.items.addSubSettings(this.mode2, this.itemWhitelist, this.itemBlacklist);
      this.metadata.addSubSettings(this.count, this.health, this.distance, this.ping, this.pops, this.colorSetting);
      this.compact.addSubSettings(this.combinePlayers, this.combineAllItems);
      this.registerSettings(this.mode, this.collapsibleSettingGroup, this.whitelist, this.blacklist, this.items, this.sortMode, this.compact, this.metadata);
      EntityTypeListConfig entityTypeListConfig = new EntityTypeListConfig("hud/entitylist", "whitelist");
      EntityTypeListConfig entityTypeListConfig2 = new EntityTypeListConfig("hud/entitylist", "blacklist");
      if (entityTypeListConfig.getFile().exists()) {
         entityTypeListConfig.read(entityTypeListConfig);
         Iterator it = entityTypeListConfig.getItems().iterator();

         while (it.hasNext()) {
            EntityTypeEntry entityTypeEntry = (EntityTypeEntry)it.next();
            this.whitelist.add(entityTypeEntry.getEntityType());
         }

         entityTypeListConfig.getFile().delete();
      }

      if (entityTypeListConfig2.getFile().exists()) {
         entityTypeListConfig2.read(entityTypeListConfig2);
         Iterator it2 = entityTypeListConfig2.getItems().iterator();

         while (it2.hasNext()) {
            EntityTypeEntry entityTypeEntry2 = (EntityTypeEntry)it2.next();
            this.blacklist.add(entityTypeEntry2.getEntityType());
         }

         entityTypeListConfig2.getFile().delete();
      }
   }

   public static EnumSetting getColorMode(EntityListHud entityListHud) {
      return entityListHud.colorMode;
   }

   @Override
   public boolean shouldUpdateAlignment() {
      if (super.shouldUpdateAlignment() && this.isDragging()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isToggled()) {
         this.entitySet.clear();
         this.entitySet.addAll(WorldUtils.getEntities(this::shouldTrackEntity));
         EntityListHud entityListHud = this;

         while (!entityListHud.entityQueue.isEmpty()) {
            Entity entity = this.entityQueue.poll();
            entityListHud = this;
            this.addEntityEntry(entity);
         }

         if (this.dirty) {
            synchronized (this) {
               this.entityTypeMap.clear();
               this.itemEntries.clear();
               this.entityEntries.clear();
               this.members.clear();
               Iterator it = WorldUtils.getEntities().iterator();

               while (it.hasNext()) {
                  Entity entity2 = (Entity)it.next();
                  if (!this.shouldTrackEntity(entity2)) {
                  } else {
                     this.addEntityEntry(entity2);
                  }
               }

               this.dirty = false;
            }
         }
      }
   }

   @Override
   public Comparator getComparator() {
      return this.sortMode.getValue().comparator;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.markDirty(true);
   }

   public static EnumSetting getColorModeAlt(EntityListHud entityListHud) {
      return entityListHud.colorMode;
   }

   private void markDirty(boolean flag) {
      this.entityTypeMap.clear();
      this.itemEntries.clear();
      this.entityEntries.clear();
      if (flag) {
         this.entitySet.clear();
         this.entitySet.addAll(WorldUtils.getEntities(this::shouldTrackEntity));
         super.members.clear();
      }

      this.dirty = true;
   }

   public static ColorSetting getColorSettingAlt(EntityListHud entityListHud) {
      return entityListHud.color;
   }

   @Override
   public void onEnable() {
      this.markDirty(true);
      super.onEnable();
   }
}
