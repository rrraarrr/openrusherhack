package org.rusherhack.client.api.feature.module;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.interfaces.IReferenceable;
import org.rusherhack.core.setting.Setting;

public final class ModuleCategory implements INamed, IReferenceable {
   public static final ModuleCategory MOVEMENT = new ModuleCategory("Movement");
   public static final ModuleCategory EXTERNAL = new ModuleCategory("External");
   public static final ModuleCategory COMBAT = new ModuleCategory("Combat");
   private static final List<ModuleCategory> moduleCategoryList = new ArrayList<>();
   public static final ModuleCategory CHAT = new ModuleCategory("Chat");
   public static final ModuleCategory MISC = new ModuleCategory("Miscellaneous");
   public static final ModuleCategory PLAYER = new ModuleCategory("Player");
   public static final ModuleCategory WORLD = new ModuleCategory("World");
   private String displayName;
   public static final ModuleCategory RENDER = new ModuleCategory("Render");
   public static final ModuleCategory CLIENT = new ModuleCategory("Client");
   private final String name;

   @Deprecated
   public static ModuleCategory[] values() {
      return (ModuleCategory[])moduleCategoryList.toArray(new ModuleCategory[0]);
   }

   public static ModuleCategory getCategoryByName(String str) {
      Iterator it = getCategories().iterator();

      while (it.hasNext()) {
         String[] strings;
         ModuleCategory moduleCategory;
         int n = (strings = (moduleCategory = (ModuleCategory)it.next()).getAliases()).length;

         for (int i = 0; i < n; i++) {
            if (strings[i].equalsIgnoreCase(str)) {
               return moduleCategory;
            }
         }
      }

      return null;
   }

   @Override
   public String getReferenceKey() {
      return String.format("module.category.%s", new Object[]{this.getName().replace(" ", "_").toLowerCase()});
   }

   public boolean isDefaultCategory() {
      if (this != CHAT && this != COMBAT && this != MISC && this != MOVEMENT && this != PLAYER && this != RENDER && this != WORLD && this != CLIENT) {
         return false;
      }

      return true;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public ModuleCategory(String str) {
      this.name = this.displayName = str;
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   public static ModuleCategory register(String str) {
      ModuleCategory moduleCategory = new ModuleCategory(str);
      registerCategory(moduleCategory);
      return moduleCategory;
   }

   private static void registerCategory(ModuleCategory moduleCategory) {
      RusherHackAPI.getRegistry().register(moduleCategory);
      moduleCategoryList.add(moduleCategory);
   }

   public static List<ModuleCategory> getCategories() {
      return ImmutableList.copyOf(moduleCategoryList);
   }

   public void setDisplayName(String str) {
      this.displayName = str;
   }

   public static void initializeCategories() {
      moduleCategoryList.clear();
      registerCategory(CHAT);
      registerCategory(COMBAT);
      registerCategory(MISC);
      registerCategory(MOVEMENT);
      registerCategory(PLAYER);
      registerCategory(RENDER);
      registerCategory(WORLD);
      registerCategory(CLIENT);
      if (RusherHackAPI.PLUGINS_ENABLED) {
         moduleCategoryList.add(EXTERNAL);
      }
   }

   public static ModuleCategory getOrRegister(String str) {
      ModuleCategory moduleCategory;
      return (moduleCategory = getCategoryByName(str)) != null ? moduleCategory : register(str);
   }
}
