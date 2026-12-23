package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.config.BindComboSerializer;
import org.rusherhack.client.impl.config.BindKeySerializer;
import org.rusherhack.client.impl.config.BindMouseSerializer;

import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap.Entry;
import net.minecraft.client.Minecraft;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.bind.IBindManager;
import org.rusherhack.client.api.bind.key.GLFWConstants;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.bind.key.MouseKey;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.events.client.input.EventKeyboard;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.internal.EventKeybindPress;
import org.rusherhack.core.bind.BindManagerBase;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.Setting;

public final class BindManager extends BindManagerBase implements IBindManager {
   private final JsonConfiguration otherBindsConfig;
   private final BindKeySerializer serializer;
   private final JsonConfiguration macroBindsConfig;
   private final JsonConfiguration moduleBindsConfig;
   private final BindComboSerializer bindComboSerializer;
   private final BindMouseSerializer bindMouseSerializer;

   @Override
   public IKey createKeyboardKey(int n) {
      return new KeyboardKey(n);
   }

   @Subscribe
   private void onKeybindPress(EventKeybindPress event) {
      this.getBindRegistry().object2ObjectEntrySet().stream().filter(a -> {
         Entry entry = a;
         return event.doesMatch((IKey)entry.getValue());
      }).forEach(a2 -> ((IBindable)a2.getKey()).onKeybindEvent());
   }

   @Subscribe(stage = Stage.ALL)
   private void onKeyboard(EventKeyboard event) {
      int action = event.getAction();
      if (action == 1 && !event.getStage().equals(Stage.POST)) {
         if (event.getKey() == 292 || !InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), 292)) {
            RusherHackClient.eventBus.post(new EventKeybindPress(event), event.getStage());
         }
      }
   }

   @Override
   public IKey parseKey(String str) {
      return GLFWConstants.fromLabel(str);
   }

   @Override
   public IKey createMouseKey(int n) {
      return new MouseKey(n);
   }

   public BindManager() {
      super();

      this.moduleBindsConfig = JsonConfiguration.createConfiguration("binds", "modules");
      this.macroBindsConfig = JsonConfiguration.createConfiguration("binds", "macros");
      this.otherBindsConfig = JsonConfiguration.createConfiguration("binds", "other");
      this.bindMouseSerializer = new BindMouseSerializer(this);
      this.bindComboSerializer = new BindComboSerializer(this);
      this.serializer = new BindKeySerializer(this);
      RusherHackClient.eventBus.subscribe(this);
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.moduleBindsConfig, this.bindMouseSerializer);
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.macroBindsConfig, this.bindComboSerializer);
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.otherBindsConfig, this.serializer);
   }

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      int action = key.getAction();
      if (action == 1 && !key.getStage().equals(Stage.POST)) {
         RusherHackClient.eventBus.post(new EventKeybindPress(key), key.getStage());
      }
   }
}
