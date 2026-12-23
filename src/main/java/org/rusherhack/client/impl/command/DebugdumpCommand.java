package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.gui.screen.RusherHackScreen;
import org.rusherhack.client.impl.module.misc.AntiPacket;
import org.rusherhack.client.impl.module.player.PacketLogger;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.CopyOnWriteArrayList;
import org.rusherhack.client.BuildInfo;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.command.FeatureCommand;
import org.rusherhack.client.api.feature.hud.HudElement;
import org.rusherhack.client.api.feature.hud.IHudElement;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.ElementBase;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.CommandUtils;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.interfaces.IReferenceable;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.IOUtils;

public final class DebugdumpCommand extends Command {
   private static final File file = new File(RusherHackClient.file2, "client.json");

   private String getKey(INamed named) {
      return named instanceof IReferenceable ? ((IReferenceable)named).getReferenceKey() : named.getName().toLowerCase().replace(" ", "_");
   }

   @CommandExecutor
   private void dumpClientJson() {
      long l = 22593538467868L;
      JsonObject json = new JsonObject();
      json.addProperty("version", BuildInfo.VERSION);
      json.addProperty("date", Date.from(Instant.now()).toGMTString());
      List list = RusherHackClient.rusherHackClient.getModuleManager().getIModuleList();
      JsonObject json2 = new JsonObject();
      Iterator it = list.iterator();

      label86:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            IModule module;
            if (!((module = (IModule)it.next()) instanceof Module)) {
               continue label86;
            }

            Module module2 = (Module)module;
            JsonObject json3 = new JsonObject();
            long l2 = 8407951862927062653L ^ l;
            json3.addProperty("name", module2.getDisplayName());
            json3.addProperty("description", module2.getDescription());
            json3.addProperty("category", module2.getCategory().getName());
            JsonArray array = new JsonArray();
            Iterator it3 = module2.getSettings().iterator();

            while (it3.hasNext()) {
               Setting setting = (Setting)it3.next();
               JsonObject json4 = new JsonObject();
               this.writeSettingJson(setting, json4);
               array.add(json4);
            }

            json3.add("settings", array);
            CommandData data;
            if ((data = RusherHackClient.rusherHackClient.getClientCommandManager().getCommandData(module2.getName())) != null) {
               JsonArray array2 = new JsonArray();
               CommandUtils.generateSyntaxList(data, true, true).forEach(array2::add);
               json3.add("commands", array2);
            }

            json2.add(module2.getName(), json3);
         }

         json.add("modules", json2);
         List list2 = RusherHackClient.rusherHackClient.getClientCommandManager().getFeatures();
         JsonObject json5 = new JsonObject();
         Iterator it4 = list2.iterator();

         label71:
         while (true) {
            Iterator it5 = it4;

            while (it5.hasNext()) {
               AbstractCommand cmd;
               if ((cmd = (AbstractCommand)it4.next()).equals(this)) {
                  continue label71;
               }

               if (cmd instanceof FeatureCommand) {
                  it5 = it4;
               } else {
                  JsonObject json6;
                  (json6 = new JsonObject()).addProperty("name", cmd.getDisplayName());
                  JsonArray array3 = new JsonArray();
                  String[] strings;
                  int n = (strings = cmd.getAliases()).length;

                  for (int i = 0; i < n; ) {
                     String str = strings[i];
                     i++;
                     array3.add(str);
                  }

                  json6.add("aliases", array3);
                  json6.addProperty("description", cmd.getDescription());
                  CommandData data2;
                  if ((data2 = RusherHackClient.rusherHackClient.getClientCommandManager().getCommandData(cmd)) != null) {
                     JsonArray array4 = new JsonArray();
                     CommandUtils.generateSyntaxList(data2, true, true).forEach(array4::add);
                     json6.add("syntax", array4);
                  }

                  json5.add(cmd.getName(), json6);
                  it5 = it4;
               }
            }

            json.add("commands", json5);
            CopyOnWriteArrayList copyOnWriteArrayList = RusherHackClient.rusherHackClient.getHudManager().getElements();
            JsonObject json7 = new JsonObject();
            Iterator it6 = copyOnWriteArrayList.iterator();

            while (it6.hasNext()) {
               IHudElement hudElement = (IHudElement)it6.next();
               JsonObject json8 = new JsonObject();
               long l3 = 7122460535507773349L ^ l;
               json8.addProperty("name", hudElement.getDisplayName());
               json8.addProperty("description", hudElement.getDescription());
               JsonArray array5 = new JsonArray();
               Iterator it7 = hudElement.getSettings().iterator();

               while (it7.hasNext()) {
                  Setting setting2 = (Setting)it7.next();
                  JsonObject json9 = new JsonObject();
                  this.writeSettingJson(setting2, json9);
                  array5.add(json9);
               }

               json8.add("settings", array5);
               json7.add(hudElement.getName(), json8);
            }

            json.add("hudElements", json7);

            try {
               JsonWriter jsonWriter = JsonConfiguration.GSON.newJsonWriter(new FileWriter(file));
               JsonConfiguration.GSON.toJson(json, jsonWriter);
               jsonWriter.close();
               return;
            } catch (Exception e) {
               RusherHackClient.logger.error("Failed to dump client data", new Object[]{e});
               return;
            }
         }
      }
   }

   private void writeSettingJson(Setting<?> setting, JsonObject json) {
      long l = 103343903135518L;
      JsonObject json2;
      (json2 = new JsonObject()).addProperty("name", setting.getDisplayName());
      String str = setting.getDescription();
      Setting setting2;
      if (setting instanceof EnumSetting setting3) {
         str = "(Enum) " + str;
         JsonObject json3 = new JsonObject();
         JsonArray array = new JsonArray();
         String[] strings;
         int n = (strings = setting3.getOptions(true)).length;

         for (int i = 0; i < n; ) {
            String str2 = strings[i];
            JsonObject json4 = new JsonObject();
            i++;
            json4.addProperty("name", str2);
            json3.add(str2, json4);
         }

         array.add(json3);
         long l2 = 5995649148755961623L ^ l;
         json2.addProperty("type", "Enum");
         json2.add("enumOptions", array);
         json2.addProperty("defaultValue", ((Enum)setting3.getDefaultValue()).name());
         setting2 = setting;
      } else {
         if (setting.getValue() != null) {
            json2.addProperty("type", setting.getValue().getClass().getSimpleName());
         }

         setting2 = setting;
      }

      JsonObject json5;
      if (setting2 instanceof NumberSetting) {
         NumberSetting setting4 = (NumberSetting)setting;
         json2.addProperty("defaultValue", (Number)setting4.getDefaultValue());
         long l3 = 5071644972532713645L ^ l;
         json5 = json2;
         json2.addProperty("min", setting4.getMinimum());
         json2.addProperty("max", setting4.getMaximum());
      } else {
         if (setting instanceof BooleanSetting setting5) {
            json2.addProperty("defaultValue", (Boolean)setting5.getDefaultValue());
         }

         json5 = json2;
      }

      json5.addProperty("description", str);
      json2.addProperty("hidden", setting.isHiddenByDefault());
      if (!setting.getSubSettings().isEmpty()) {
         JsonArray array2 = new JsonArray();
         Iterator it = setting.getSubSettings().iterator();

         while (it.hasNext()) {
            Setting setting6 = (Setting)it.next();
            JsonObject json6 = new JsonObject();
            this.writeSettingJson(setting6, json6);
            array2.add(json6);
         }

         json2.add("subSettings", array2);
      }

      json.add(setting.getName(), json2);
   }

   public DebugdumpCommand() {
      super("debugdump", "description");

   }

   @CommandExecutor(subCommand = "language")
   private void dumpLanguageFile() {
      Throwable t = null;
      Setting[] settings = new Setting[0];
      File file2;
      IOUtils.createFile(file2 = new File(RusherHackClient.file2, "en-US.lang"));
      HashMap map = new HashMap();
      StringJoiner joiner;
      (joiner = new StringJoiner("\n")).add("# categories");
      Iterator it = ModuleCategory.getCategories().iterator();

      for (Iterator it2 = it; it2.hasNext(); it2 = it) {
         ModuleCategory moduleCategory = (ModuleCategory)it.next();
         Object[] args = new Object[]{this.getKey(moduleCategory), null};
         args[1] = moduleCategory.getDisplayName();
         joiner.add(String.format("%s.name=%s", args));
      }

      joiner.add("");
      joiner.add("");
      joiner.add("");
      joiner.add("# panels");
      Iterator it3 = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().getElements().iterator();

      while (it3.hasNext()) {
         ElementBase elementBase;
         if ((elementBase = (ElementBase)it3.next()) instanceof PanelBase) {
            PanelBase panelBase = (PanelBase)elementBase;
            Object[] args2 = new Object[]{panelBase.getReferenceKey(), null};
            args2[1] = panelBase.getDisplayName();
            joiner.add(String.format("%s.name=%s", args2));
         }
      }

      Iterator it4 = RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().getElements().iterator();

      while (it4.hasNext()) {
         ElementBase elementBase2;
         if ((elementBase2 = (ElementBase)it4.next()) instanceof PanelBase) {
            PanelBase panelBase2 = (PanelBase)elementBase2;
            Object[] args3 = new Object[]{panelBase2.getReferenceKey(), null};
            args3[1] = panelBase2.getDisplayName();
            joiner.add(String.format("%s.name=%s", args3));
         }
      }

      joiner.add("");
      joiner.add("");
      joiner.add("");
      joiner.add("# screens");
      Iterator it5 = RusherHackClient.rusherHackClient.getThemeManager().getRusherHackScreenList().iterator();

      for (Iterator it6 = it5; it6.hasNext(); it6 = it5) {
         RusherHackScreen rusherHackScreen = (RusherHackScreen)it5.next();
         Object[] args4 = new Object[]{rusherHackScreen.getReferenceKey(), null};
         args4[1] = rusherHackScreen.getDisplayName();
         joiner.add(String.format("%s.name=%s", args4));
      }

      joiner.add("");
      joiner.add("");
      joiner.add("");
      joiner.add("# modules");
      Iterator it7 = RusherHackClient.rusherHackClient.getModuleManager().getIModuleList().iterator();
      Iterator it8 = it7;

      while (it8.hasNext()) {
         IModule module;
         if ((module = (IModule)it7.next()).getName().equalsIgnoreCase("debug")) {
            it8 = it7;
         } else {
            String key = this.getKey(module);
            Object[] args5 = new Object[]{key, null};
            args5[1] = module.getDisplayName();
            joiner.add(String.format("%s.name=%s", args5));
            args5 = new Object[]{key, null};
            args5[1] = module.getDescription();
            joiner.add(String.format("%s.description=%s", args5));
            map.putIfAbsent(module.getDisplayName(), new ArrayList());
            ((List)map.get(module.getDisplayName())).add(module);

            for (Setting setting : module.getSettings()) {
               String key2 = this.getKey(setting);
               args5 = new Object[]{key2, null};
               args5[1] = setting.getDisplayName();
               joiner.add(String.format("%s.name=%s", args5));
               args5 = new Object[]{key2, null};
               args5[1] = setting.getDescription();
               joiner.add(String.format("%s.description=%s", args5));
               Iterator it9 = setting.getAllSubSettings().iterator();

               for (Iterator it10 = it9; it10.hasNext(); it10 = it9) {
                  Setting setting2 = (Setting)it9.next();
                  if (module.equals(AntiPacket.INSTANCE) || module.equals(PacketLogger.INSTANCE)) {
                     break;
                  }

                  String key3 = this.getKey(setting2);
                  args5 = new Object[]{key3, null};
                  args5[1] = setting2.getDisplayName();
                  joiner.add(String.format("%s.name=%s", args5));
                  args5 = new Object[]{key3, null};
                  args5[1] = setting2.getDescription();
                  joiner.add(String.format("%s.description=%s", args5));
               }
            }

            joiner.add("");
            it8 = it7;
         }
      }

      joiner.add("");
      joiner.add("");
      joiner.add("");
      joiner.add("# hud elements");
      Iterator it11 = RusherHackClient.rusherHackClient.getHudManager().getElements().iterator();

      for (Iterator it12 = it11; it12.hasNext(); it12 = it11) {
         HudElement hudElement = (HudElement)it11.next();
         String key4 = this.getKey(hudElement);
         Object[] args6 = new Object[]{key4, null};
         args6[1] = hudElement.getDisplayName();
         joiner.add(String.format("%s.name=%s", args6));
         args6 = new Object[]{key4, null};
         args6[1] = hudElement.getDescription();
         joiner.add(String.format("%s.description=%s", args6));

         for (Setting setting3 : hudElement.getSettings()) {
            String key5 = this.getKey(setting3);
            args6 = new Object[]{key5, null};
            args6[1] = setting3.getDisplayName();
            joiner.add(String.format("%s.name=%s", args6));
            args6 = new Object[]{key5, null};
            args6[1] = setting3.getDescription();
            joiner.add(String.format("%s.description=%s", args6));
            Iterator it13 = setting3.getAllSubSettings().iterator();

            for (Iterator it14 = it13; it14.hasNext(); it14 = it13) {
               Setting setting4 = (Setting)it13.next();
               String key6 = this.getKey(setting4);
               args6 = new Object[]{key6, null};
               args6[1] = setting4.getDisplayName();
               joiner.add(String.format("%s.name=%s", args6));
               args6 = new Object[]{key6, null};
               args6[1] = setting4.getDescription();
               joiner.add(String.format("%s.description=%s", args6));
            }
         }

         joiner.add("");
      }

      joiner.add("");
      joiner.add("");
      joiner.add("");
      joiner.add("# windows");
      Iterator it15 = RusherHackClient.rusherHackClient.getWindowManager().getFeatures().iterator();

      for (Iterator it16 = it15; it16.hasNext(); it16 = it15) {
         Window window = (Window)it15.next();
         String key7 = this.getKey(window);
         Object[] args7 = new Object[]{key7, null};
         args7[1] = window.getDisplayName();
         joiner.add(String.format("%s.name=%s", args7));
         args7 = new Object[]{key7, null};
         args7[1] = window.getDescription();
         joiner.add(String.format("%s.description=%s", args7));

         for (Setting setting5 : window.getSettings()) {
            String key8 = this.getKey(setting5);
            args7 = new Object[]{key8, null};
            args7[1] = setting5.getDisplayName();
            joiner.add(String.format("%s.name=%s", args7));
            args7 = new Object[]{key8, null};
            args7[1] = setting5.getDescription();
            joiner.add(String.format("%s.description=%s", args7));
            Iterator it17 = setting5.getAllSubSettings().iterator();

            for (Iterator it18 = it17; it18.hasNext(); it18 = it17) {
               Setting setting6 = (Setting)it17.next();
               String key9 = this.getKey(setting6);
               args7 = new Object[]{key9, null};
               args7[1] = setting6.getDisplayName();
               joiner.add(String.format("%s.name=%s", args7));
               args7 = new Object[]{key9, null};
               args7[1] = setting6.getDescription();
               joiner.add(String.format("%s.description=%s", args7));
            }
         }

         joiner.add("");
      }

      try {
         FileWriter fileWriter = new FileWriter(file2, false);

         try {
            fileWriter.write(joiner.toString());
         } catch (Throwable e) {
            label66: {
               try {
                  fileWriter.close();
               } catch (Throwable e2) {
                  t = e2;
                  break label66;
               }

               t = e;
               if (settings != null) {
                  throw e;
               }
            }

            Throwable t2 = t;
            e.addSuppressed(t2);
            throw e;
         }

         fileWriter.close();
      } catch (IOException e3) {
         throw new RuntimeException(e3);
      }
   }
}
