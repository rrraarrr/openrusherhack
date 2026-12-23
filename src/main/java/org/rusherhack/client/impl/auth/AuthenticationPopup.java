package org.rusherhack.client.impl.auth;
import org.rusherhack.client.impl.gui.window.AltManagerWindow;

import com.mojang.authlib.exceptions.AuthenticationException;
import net.minecraft.util.Util;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.window.PopupWindow;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.ParagraphComponent;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.view.SimpleView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.logging.Logger;
import org.rusherhack.core.utils.Timer;

public final class AuthenticationPopup extends PopupWindow {
   private final Timer timer;
   private final MicrosoftAuthFlow microsoftAuthFlow;
   private MicrosoftAuthToken microsoftAuthToken;
   public final AltManagerWindow altManagerWindow;
   private final TextComponent textComponent;
   private final AltAccount altAccount;
   private long pollIntervalMs;

   public AuthenticationPopup(AltManagerWindow altManagerWindow2, boolean flag) {
      super("Authentication", altManagerWindow2, 250.0, 100.0);
      this.altManagerWindow = altManagerWindow2;
      this.microsoftAuthToken = null;
      this.pollIntervalMs = 5000L;
      this.timer = new Timer();
      this.timer.reset();
      WindowView windowView = super.rootView;
      if (super.rootView instanceof SimpleView) {
         SimpleView simpleView;
         (simpleView = (SimpleView)windowView).setContentPadding(10.0);
      }

      this.microsoftAuthFlow = new MicrosoftAuthFlow();
      this.altAccount = new AltAccount("", "");
      this.microsoftAuthFlow.loadAccount(this.altAccount);
      if (flag) {
         this.altAccount.favorite = true;
      }

      ParagraphComponent paragraphComponent = new ParagraphComponent(this);
      this.addContent(paragraphComponent);
      TextComponent textComponent2;
      this.addContent(textComponent2 = new TextComponent(this));
      this.textComponent = new TextComponent(this, "Connecting...");
      this.addContent(this.textComponent);
      ComboContent comboContent;
      this.addContent(comboContent = new ComboContent(this));
      ButtonComponent buttonComponent = new ButtonComponent(this, "Cancel", this::onClose);
      comboContent.addContent(buttonComponent, ComboContent$AnchorSide.RIGHT);
      CryptoUtils.submitTask(() -> {
         try {
            this.microsoftAuthToken = this.microsoftAuthFlow.requestDeviceCode();
            if (this.microsoftAuthToken != null && this.microsoftAuthToken.userCode != null) {
               this.pollIntervalMs = this.microsoftAuthToken.interval * 1000L;
               paragraphComponent.setText("Please go to aka.ms/remoteconnect and enter the code below to authenticate.");
               textComponent2.setText("Code: " + this.microsoftAuthToken.userCode);
               this.textComponent.setText("Waiting for authentication...");
               ButtonComponent buttonComponent2 = new ButtonComponent(this, "Check", () -> {
                  this.timer.reset();
                  this.textComponent.setText("Checking...");
                  if (this.checkAuthStatus()) {
                     this.onClose();
                  } else {
                     this.textComponent.setText("Waiting for authentication...");
                  }
               });
               ButtonComponent buttonComponent3 = new ButtonComponent(this, "Copy", () -> Globals.mc.keyboardHandler.setClipboard(this.microsoftAuthToken.userCode));
               comboContent.addContent(buttonComponent3, ComboContent$AnchorSide.RIGHT);
               comboContent.addContent(buttonComponent2, ComboContent$AnchorSide.RIGHT);

               try {
                  Util.getPlatform().openUri(this.microsoftAuthToken.uRI);
                  Globals.mc.keyboardHandler.setClipboard(this.microsoftAuthToken.userCode);
               } catch (Throwable e) {
                  RusherHackClient.logger.error("Failed to open browser!", new Object[]{e});
               }
            } else {
               RusherHackClient.logger.error("Failed to connect!");
               paragraphComponent.setText("Failed to connect!");
            }
         } catch (Throwable e2) {
            RusherHackClient.logger.error("Failed to connect!", new Object[]{e2});
            paragraphComponent.setText("Failed to connect!");
         }
      });
   }

   @Override
   public void tick() {
      if (this.microsoftAuthToken != null && this.timer.passed(this.pollIntervalMs)) {
         this.timer.reset();
         CryptoUtils.executorService2.submit(() -> {
            this.textComponent.setText("Checking...");
            AuthenticationPopup authenticationPopup;
            if (this.checkAuthStatus()) {
               authenticationPopup = this;
               this.onClose();
            } else {
               authenticationPopup = this;
               this.textComponent.setText("Waiting for authentication...");
            }

            authenticationPopup.timer.reset();
         });
      }

      super.tick();
   }

   public boolean checkAuthStatus() {

      try {
         if (AltManager.DEBUG) {
            RusherHackClient.logger.info("alt manager 1");
         }

         MicrosoftAuthCodeResponse microsoftAuthCodeResponse = this.microsoftAuthFlow.pollDeviceCode(this.microsoftAuthToken.deviceCode);
         if (AltManager.DEBUG) {
            RusherHackClient.logger.info("alt manager 2");
         }

         if (microsoftAuthCodeResponse != null) {
            if (AltManager.DEBUG) {
               RusherHackClient.logger.info("alt manager 3");
            }

            this.microsoftAuthFlow.applyAuthResponse(microsoftAuthCodeResponse);
            if (AltManager.DEBUG) {
               RusherHackClient.logger.info("alt manager 4");
            }

            RusherHackClient.rusherHackClient.getAltManager().refreshAlt(this.altAccount);
            if (AltManager.DEBUG) {
               RusherHackClient.logger.info("alt manager 5");
            }

            return true;
         }

         if (AltManager.DEBUG) {
            RusherHackClient.logger.info("alt manager 6");
         }
      } catch (AuthenticationException e) {
         Logger logger = RusherHackClient.logger;
         String text = e.getMessage();
         logger.error(text, new Object[]{e});
         this.altManagerWindow.setStatusText("Failed to add Minecraft account: " + e.getMessage());
         return true;
      } catch (Throwable e2) {
         RusherHackClient.logger.error("Failed to check alt status!", new Object[]{e2});
      }

      return false;
   }
}
