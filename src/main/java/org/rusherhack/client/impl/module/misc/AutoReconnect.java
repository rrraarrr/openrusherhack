package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.gui.screen.AutoReconnectScreen;
import org.rusherhack.client.impl.gui.screen.AutoReconnectSlider;
import java.text.DecimalFormat;
import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.gui.IMixinScreen;
import org.rusherhack.client.api.events.client.screen.EventScreen$BuildButtons;
import org.rusherhack.client.api.events.client.screen.EventScreen$Initialize;
import org.rusherhack.client.api.events.render.EventRenderScreen;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventServerConnect;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class AutoReconnect extends ToggleableModule {
   public final NumberSetting<Double> delay = new NumberSetting<>("Delay", 5.0, 1.0, 60.0).incremental(0.1);
   public long disconnectTime;
   private static ServerData serverData = null;
   private Button button;
   public static AutoReconnect INSTANCE;
   public final DecimalFormat decimalFormat;
   private Button y;
   private AbstractSliderButton abstractSliderButton;
   private final BooleanSetting hide = new BooleanSetting("Hide", false);

   @Subscribe(stage = Stage.ON)
   private void onRenderScreen(EventRenderScreen event) {
      Screen screen;
      if ((screen = event.getScreen()) instanceof DisconnectedScreen) {
         AutoReconnectScreen autoReconnectScreen;
         DisconnectedScreen disconnectedScreen;
         boolean flag = !((disconnectedScreen = (DisconnectedScreen)screen) instanceof AutoReconnectScreen && !(autoReconnectScreen = (AutoReconnectScreen)disconnectedScreen).isReauthenticated());

         long l = (long)(this.delay.getValue() * 1000.0 - (System.currentTimeMillis() - this.disconnectTime));
         if (this.button != null) {
            MutableComponent component = Component.literal("AutoReconnect");
            if (this.isToggled()) {
               component.append(Component.literal(" " + l + "ms").withStyle(ChatFormatting.GREEN));
               if (l <= 0L && flag) {
                  this.reconnect();
                  return;
               }
            } else {
               component.append(Component.literal(" OFF").withStyle(ChatFormatting.RED));
            }

            this.button.setMessage(component);
         }
      }
   }

   private void reconnect() {
      RusherHackAPI.schedule(() -> {
         if (serverData == null) {
            Globals.mc.setScreen(new SelectWorldScreen(new TitleScreen()));
         } else {
            ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), Globals.mc, ServerAddress.parseString(serverData.ip), serverData, false, null);
         }
      });
   }

   @Override
   public void onEnable() {
      this.disconnectTime = System.currentTimeMillis();
   }

   public AutoReconnect() {
      super("AutoReconnect", "Automatically reconnect to servers", ModuleCategory.MISC);
      this.y = null;
      this.button = null;
      this.abstractSliderButton = null;
      this.decimalFormat = new DecimalFormat("0.#");
      INSTANCE = this;
      this.registerSettings(this.delay, this.hide);
   }

   @Override
   public boolean isListening() {
      if (!(Boolean)this.hide.getValue()) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onServerConnect(EventServerConnect event) {
      serverData = event.getServerData();
   }

   @Subscribe
   private void onScreenBuildButtons(EventScreen$BuildButtons buildButtons) {
      long l = 24594154569657L;
      Screen screen;
      if ((screen = buildButtons.getScreen()) instanceof DisconnectedScreen) {
         DisconnectedScreen disconnectedScreen = (DisconnectedScreen)screen;
         buildButtons.getElements().remove(this.y);
         buildButtons.getElements().remove(this.button);
         buildButtons.getElements().remove(this.abstractSliderButton);
         int n = Globals.mc.getWindow().getGuiScaledWidth();
         Button button2 = null;
         Iterator it = buildButtons.getElements().iterator();

         label39:
         while (true) {
            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               Renderable renderable;
               Button button3;
               if (!((renderable = (Renderable)it.next()) instanceof Button) || (button3 = (Button)renderable).getX() < n / 2 - 101) {
                  continue label39;
               }

               if (button3.getX() <= n / 2 + 101) {
                  if (button2 == null || button3.getY() > button2.getY()) {
                     button2 = button3;
                     if (button3.getWidth() == 150) {
                        button3.setX(button3.getX() - 25);
                        button3.setWidth(200);
                     }
                  }
                  continue label39;
               }
            }

            this.y = Button.builder(Component.literal("Reconnect"), a -> this.reconnect())
               .size(button2.getWidth(), button2.getHeight())
               .pos(button2.getX(), button2.getY() + button2.getHeight() + 2)
               .build();
            long l2 = 4999508817124622100L ^ l;
            this.button = Button.builder(Component.literal("AutoReconnect"), a2 -> this.toggle())
               .size(this.y.getWidth(), this.y.getHeight())
               .pos(this.y.getX(), this.y.getY() + this.y.getHeight() + 2)
               .build();
            this.abstractSliderButton = new AutoReconnectSlider(
               this,
               this.button.getX(),
               this.button.getY() + this.button.getHeight() + 2,
               this.button.getWidth(),
               this.button.getHeight(),
               Component.literal("Delay: " + this.decimalFormat.format(this.delay.getValue()) + "s"),
               this.delay.getValue() / this.delay.getMaximum()
            );
            ((IMixinScreen)disconnectedScreen).invokeAddRenderableWidget(this.y);
            ((IMixinScreen)disconnectedScreen).invokeAddRenderableWidget(this.button);
            ((IMixinScreen)disconnectedScreen).invokeAddRenderableWidget(this.abstractSliderButton);
            return;
         }
      }
   }

   @Subscribe
   private void onScreenInitialize(EventScreen$Initialize initialize) {
      if (initialize.getScreen() instanceof DisconnectedScreen) {
         this.disconnectTime = System.currentTimeMillis();
      }
   }
}
