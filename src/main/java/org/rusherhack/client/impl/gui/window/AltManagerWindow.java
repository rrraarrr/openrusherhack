package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.gui.list.AltItemContent;
import org.rusherhack.client.impl.gui.list.AltsListView;
import org.rusherhack.client.impl.gui.screen.AutoReconnectScreen;
import org.rusherhack.client.impl.auth.AltAccount;
import org.rusherhack.client.impl.auth.AltManager;
import org.rusherhack.client.impl.auth.AuthenticationPopup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.gui.IMixinDisconnectedScreen;
import org.rusherhack.client.api.events.client.screen.EventScreen$Change;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class AltManagerWindow extends ResizeableWindow {
   private final TabbedView tabbedView;
   private final ListView<AltItemContent> listView;
   private final TextComponent textComponent;
   public final List<AltItemContent> altItemContentList;
   private final List<AltItemContent> altItemContentList2 = Collections.synchronizedList(new ArrayList<>());
   private final BooleanSetting autoReauth;
   public static AltManagerWindow INSTANCE;
   private boolean needsRefresh;
   private final ListView<AltItemContent> listView2;

   public void setStatusText(String str) {
      this.textComponent.setText(str);
   }

   @Override
   public WindowView getRootView() {
      return this.tabbedView;
   }

   public AltManagerWindow() {
      super("Alt Manager", 460.0, 100.0, 250.0, 200.0);
      this.altItemContentList = Collections.synchronizedList(new ArrayList<>());
      this.needsRefresh = true;
      this.autoReauth = new BooleanSetting("AutoReauth", false);
      INSTANCE = this;
      this.registerSettings(new Setting[]{this.autoReauth});

      AltManagerWindow altManagerWindow;
      label14: {
         try {
            this.setIcon(new VectorGraphic("rusherhack/graphics/windows/altmanager_window.svg", 64, 64));
         } catch (Exception e) {
            RusherHackClient.logger.error("Failed to load icon for AltManager window", new Object[]{e});
            altManagerWindow = this;
            break label14;
         }

         altManagerWindow = this;
      }

      altManagerWindow.setMinWidth(200.0);
      this.setMinHeight(100.0);
      this.listView = new AltsListView(this, "Accounts", this.altItemContentList2);
      this.listView2 = new AltsListView(this, "Favorites", this.altItemContentList);
      this.textComponent = new TextComponent(this, String.format("Logged in as %s", new Object[]{Globals.mc.getUser().getName()}));
      ButtonComponent buttonComponent;
      (buttonComponent = new ButtonComponent(this, "Login", () -> {
         AltManagerWindow altManagerWindow2 = this;
         AltItemContent altItemContent;
         if ((altItemContent = (AltItemContent)((AltsListView)((TabbedView)altManagerWindow2.getRootView()).getActiveTabView()).getSelectedItem()) != null) {
            RusherHackClient.rusherHackClient.getAltManager().loginAsync(altItemContent.account);
         }
      })).setPredicate(a -> {
         if (((AltsListView)((TabbedView)this.getRootView()).getActiveTabView()).getSelectedItem() != null) {
            return true;
         } else {
            return false;
         }
      });
      ButtonComponent buttonComponent2 = new ButtonComponent(this, "Add", () -> RusherHackAPI.getWindowManager().popupWindow(new AuthenticationPopup(this, false)));
      ButtonComponent buttonComponent3 = new ButtonComponent(this, "Offline Login", () -> RusherHackAPI.getWindowManager().popupWindow(new OfflineLoginPopup(this)));
      ComboContent comboContent = new ComboContent(this);
      comboContent.addContent(buttonComponent, ComboContent$AnchorSide.RIGHT);
      comboContent.addContent(buttonComponent2, ComboContent$AnchorSide.RIGHT);
      comboContent.addContent(buttonComponent3, ComboContent$AnchorSide.RIGHT);
      this.tabbedView = new TabbedView(this, List.of(this.listView, this.listView2, this.textComponent, comboContent));
      RusherHackClient.eventBus.subscribe(this);
   }

   @Subscribe
   private void onScreenChange(EventScreen$Change change) {
      long l = 8104161850353L;
      Screen screen;
      if ((Boolean)this.autoReauth.getValue() && !(change.getTo() instanceof AutoReconnectScreen) && (screen = change.getTo()) instanceof DisconnectedScreen) {
         DisconnectedScreen disconnectedScreen;
         Component component = ((IMixinDisconnectedScreen)(disconnectedScreen = (DisconnectedScreen)screen)).getDetails().reason();
         long l2 = 3123497947603217218L ^ l;
         MutableComponent component2 = Component.translatable(
            "disconnect.loginFailedInfo", new Object[]{Component.translatable("disconnect.loginFailedInfo.invalidSession")}
         );
         if (component != null && component.getString().equals(component2.getString())) {
            String name = Globals.mc.getUser().getName();
            Iterator it = RusherHackClient.rusherHackClient.getAltManager().getAlts().iterator();

            while (it.hasNext()) {
               AltAccount altAccount;
               if ((altAccount = (AltAccount)it.next()).alias.equalsIgnoreCase(name)) {
                  AutoReconnectScreen autoReconnectScreen = new AutoReconnectScreen(change.getFrom(), RusherHackClient.rusherHackClient.getAltManager().loginAsync(altAccount));
                  change.setScreen(autoReconnectScreen);
                  return;
               }
            }
         }
      }
   }

   public void markDirty() {
      this.needsRefresh = true;
   }

   @Override
   public void tick() {
      if (this.needsRefresh) {
         this.altItemContentList2.clear();
         this.altItemContentList.clear();
         Iterator it = RusherHackClient.rusherHackClient.getAltManager().getAlts().iterator();

         while (it.hasNext()) {
            AltAccount altAccount;
            AltAccount altAccount2 = altAccount = (AltAccount)it.next();
            this.altItemContentList2.add(new AltItemContent(altAccount, this.listView));
            if (altAccount2.favorite) {
               this.altItemContentList.add(new AltItemContent(altAccount, this.listView2));
            }
         }

         this.listView.resort();
         this.listView2.resort();
         this.needsRefresh = false;
      }

      super.tick();
   }
}
