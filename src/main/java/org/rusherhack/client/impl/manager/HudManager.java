package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.hud.ArmorHud;
import org.rusherhack.client.impl.hud.InventoryHud;
import org.rusherhack.client.impl.hud.KeystrokesHud;
import org.rusherhack.client.impl.hud.LogoHud;
import org.rusherhack.client.impl.hud.PlayerViewHud;
import org.rusherhack.client.impl.hud.BindListHud;
import org.rusherhack.client.impl.hud.BiomeHud;
import org.rusherhack.client.impl.hud.CrystalCounterHud;
import org.rusherhack.client.impl.hud.DirectionHud;
import org.rusherhack.client.impl.hud.DubCounterHud;
import org.rusherhack.client.impl.hud.DurabilityHud;
import org.rusherhack.client.impl.hud.EntityListHud;
import org.rusherhack.client.impl.hud.FPSHud;
import org.rusherhack.client.impl.hud.FeatureListHud;
import org.rusherhack.client.impl.hud.HungerHud;
import org.rusherhack.client.impl.hud.IPHud;
import org.rusherhack.client.impl.hud.MacroListHud;
import org.rusherhack.client.impl.hud.MemoryHud;
import org.rusherhack.client.impl.hud.NameHud;
import org.rusherhack.client.impl.hud.OnlineTimeHud;
import org.rusherhack.client.impl.hud.PingHud;
import org.rusherhack.client.impl.hud.PlayerCountHud;
import org.rusherhack.client.impl.hud.PositionHud;
import org.rusherhack.client.impl.hud.PotionEffectsHud;
import org.rusherhack.client.impl.hud.ProfileHud;
import org.rusherhack.client.impl.hud.QueueHud;
import org.rusherhack.client.impl.hud.ServerBrandHud;
import org.rusherhack.client.impl.hud.SpeedHud;
import org.rusherhack.client.impl.hud.TPSHud;
import org.rusherhack.client.impl.hud.TimeHud;
import org.rusherhack.client.impl.hud.WatermarkHud;
import org.rusherhack.client.impl.hud.WeatherHud;
import org.rusherhack.client.impl.module.client.HUD;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Iterator;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.config.Configuration;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.feature.hud.HudElement;
import org.rusherhack.client.api.feature.hud.IHudElement;
import org.rusherhack.client.api.system.IHudManager;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.serialize.JsonSerializable;

public final class HudManager implements IHudManager, JsonSerializable {
   private final JsonConfiguration jsonConfiguration;
   private final CopyOnWriteArrayList<HudElement> hudElementList;

   @Override
   public double getScale() {
      return HUD.scale.getValue();
   }

   @Override
   public Color getSecondaryColor() {
      return HUD.themeSync.getValue() ? RusherHackClient.rusherHackClient.getThemeManager().getHudTheme().getPrimaryColor() : HUD.secondary.getValue();
   }

   @Override
   public boolean isGlobalColorSynced() {
      return (Boolean)HUD.global.getValue();
   }

   public CopyOnWriteArrayList<HudElement> getElements() {
      return this.hudElementList;
   }

   public boolean fromJson(JsonElement element) {
      Iterator it = element.getAsJsonArray().iterator();

      while (it.hasNext()) {
         JsonElement element2;
         if (!(element2 = (JsonElement)it.next()).isJsonObject()) {
         } else {
            JsonObject json;
            String str = (json = element2.getAsJsonObject()).get("name").getAsString();
            this.getFeature(str).ifPresent(a -> {
               a.deserialize(json);
               this.moveToTop(a);
            });
         }
      }

      return true;
   }

   public <T extends IFeature> T getElement(Class<T> cls) {
      Iterator it = this.hudElementList.iterator();

      while (it.hasNext()) {
         IHudElement hudElement;
         if ((hudElement = (IHudElement)it.next()).getClass() == cls) {
            return (T)hudElement;
         }
      }

      return null;
   }

   public HudManager() {
      super();

      this.jsonConfiguration = JsonConfiguration.createConfiguration("hud");
      this.hudElementList = new CopyOnWriteArrayList<>();
      this.registerDefaultElements();
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.jsonConfiguration, this);
   }

   @Override
   public void moveToTop(HudElement hudElement) {
      this.hudElementList.remove(hudElement);
      this.hudElementList.add(hudElement);
   }

   @Override
   public Color getModuleToggleColor(boolean flag) {
      return flag ? HUD.enableColor.getValue() : HUD.disableColor.getValue();
   }

   private void registerDefaultElements() {
      this.registerElement(new WatermarkHud());
      this.registerElement(new FPSHud());
      this.registerElement(new MemoryHud());
      this.registerElement(new BindListHud());
      this.registerElement(new FeatureListHud());
      this.registerElement(new MacroListHud());
      this.registerElement(new LogoHud());
      this.registerElement(new ProfileHud());
      this.registerElement(new ArmorHud());
      this.registerElement(new CrystalCounterHud());
      this.registerElement(new DirectionHud());
      this.registerElement(new DurabilityHud());
      this.registerElement(new HungerHud());
      this.registerElement(new InventoryHud());
      this.registerElement(new KeystrokesHud());
      this.registerElement(new NameHud());
      this.registerElement(new PlayerViewHud());
      this.registerElement(new PositionHud());
      this.registerElement(new PotionEffectsHud());
      this.registerElement(new SpeedHud());
      this.registerElement(new BiomeHud());
      this.registerElement(new DubCounterHud());
      this.registerElement(new EntityListHud());
      this.registerElement(new IPHud());
      this.registerElement(new OnlineTimeHud());
      this.registerElement(new PingHud());
      this.registerElement(new PlayerCountHud());
      this.registerElement(new QueueHud());
      this.registerElement(new ServerBrandHud());
      this.registerElement(new TimeHud());
      this.registerElement(new TPSHud());
      this.registerElement(new WeatherHud());
   }

   @Override
   public boolean isThemeColorSynced() {
      return (Boolean)HUD.themeSync.getValue();
   }

   public JsonElement toJson() {
      JsonArray array = new JsonArray();
      Iterator it = this.hudElementList.iterator();

      while (it.hasNext()) {
         IHudElement hudElement;
         if ((hudElement = (IHudElement)it.next()).shouldSerialize(false)) {
            array.add((JsonElement)hudElement.serialize());
         }
      }

      return array;
   }

   public Configuration getJsonConfiguration() {
      return this.jsonConfiguration;
   }

   @Override
   public Optional<HudElement> getFeature(String str) {
      Iterator it = this.hudElementList.iterator();

      while (it.hasNext()) {
         String[] strings;
         HudElement hudElement;
         int n = (strings = (hudElement = (HudElement)it.next()).getAliases()).length;

         for (int i = 0; i < n; i++) {
            if (strings[i].equalsIgnoreCase(str)) {
               return Optional.of(hudElement);
            }
         }
      }

      return Optional.empty();
   }

   @Override
   public Color getBackgroundColor() {
      return HUD.color.getValue();
   }

   public void registerElement(HudElement hudElement) {
      this.hudElementList.add(hudElement);
      RusherHackClient.eventBus.subscribe(hudElement);
      RusherHackClient.rusherHackClient.getRusherHackRegistry().register(hudElement);
   }

   @Override
   public Color getPrimaryColor() {
      return HUD.themeSync.getValue() ? RusherHackClient.rusherHackClient.getThemeManager().getHudTheme().getPrimaryColor() : HUD.primary.getValue();
   }
   public void registerFeature(org.rusherhack.client.api.feature.hud.HudElement _a0) { this.registerElement(_a0); }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
   public java.util.concurrent.CopyOnWriteArrayList getFeatures() { return this.getElements(); }
}
