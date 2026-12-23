package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.impl.util.TranslateCacheKey;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.TranslateHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.events.client.chat.EventAddChat;
import org.rusherhack.client.api.events.client.chat.EventChatCommand;
import org.rusherhack.client.api.events.client.chat.EventChatMessage;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ModeSetting;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.WebUtils;
import org.rusherhack.client.api.utils.WebUtils$FormBuilder;
import org.rusherhack.client.api.utils.objects.PlayerMessage;
import org.rusherhack.client.api.utils.objects.PlayerMessage$Whisper;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.locale.Language;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class Translate extends ToggleableModule {
   private boolean addingTranslatedMessage;
   private final BooleanSetting notice = new BooleanSetting("Notice", true);
   private final BooleanSetting sending = new BooleanSetting("Sending", "Translate messages you send", false);
   private final StringSetting token = new StringSetting("Token", "API key for the server", "abcd1234");
   private final ModeSetting<Language> targetLanguage;
   private final ModeSetting<Language> myLanguage = new ModeSetting<>("My Language", "The language you understand best", null);
   private final BooleanSetting keepOriginal = new BooleanSetting("KeepOriginal", true);
   private final BooleanSetting libreTranslate = new BooleanSetting("LibreTranslate", "Use a custom LibreTranslate server", false);
   private final StringSetting uRL;
   private final BooleanSetting privateMessages = new BooleanSetting("Private Messages", "Translate private messages", true);
   private final AtomicBoolean atomicBoolean;
   private final BooleanSetting notice2 = new BooleanSetting("Notice", true);
   private final BooleanSetting receiving = new BooleanSetting("Receiving", "Translate messages you receive", false);

   @Override
   public String getMetadata() {
      Object[] args = new Object[]{this.myLanguage.getDisplayValue(), null};
      args[1] = this.targetLanguage.getDisplayValue() + (this.libreTranslate.getValue() ? " (custom)" : "");
      return String.format("%s, %s", args);
   }

   private TranslateCacheKey translateLibre(String str, Language language) throws Exception {
      HttpResponse httpResponse;
      if ((httpResponse = WebUtils.sendRequest(
               WebUtils.newFormPostRequest(
                     URI.create((String)this.uRL.getValue() + "/translate"),
                     WebUtils$FormBuilder.create().add("q", str).add("source", "auto").add("target", language.getName()).add("api_key", (String)this.token.getValue())
                  )
                  .build(),
               WebUtils.ofJson(JsonObject.class)
            ))
            .statusCode()
         != 200) {
         throw new Exception("Unexpected response");
      }

      JsonObject json = (JsonObject)httpResponse.body();
      String str2 = json.get("translatedText").getAsString();
      String str3 = json.get("detectedLanguage").getAsJsonObject().get("language").getAsString();
      return new TranslateCacheKey(str2, str3);
   }

   @Subscribe
   private void onChatMessage(EventChatMessage event) {
      if ((Boolean)this.sending.getValue() && !this.atomicBoolean.get()) {
         String text = event.getMessage();
         if (!this.targetLanguage.getValue().equals(this.myLanguage.getValue())) {
            if (!text.startsWith("!") && !text.startsWith("#") && !text.startsWith(".")) {
               event.setCancelled(true);
               if ((Boolean)this.notice2.getValue()) {
                  Globals.mc
                     .gui
                     .getChat()
                     .addMessage(Component.literal("Translating \"" + text + "\" to " + this.targetLanguage.getValue().getDisplayName()).withStyle(ChatFormatting.GRAY));
               }

               CryptoUtils.executorService2
                  .execute(
                     () -> {
                        Translate translate = this;

                        try {
                           TranslateCacheKey translateCacheKey = translate.libreTranslate.getValue() && !((String)translate.uRL.getValue()).isBlank() && !((String)translate.token.getValue()).isBlank()
                              ? translate.translateLibre(text, translate.targetLanguage.getValue())
                              : translate.translateRusherHack(text, translate.targetLanguage.getValue());
                           RusherHackAPI.schedule(() -> {
                              boolean flag = true;
                              this.atomicBoolean.set(true);
                              Globals.mc.player.connection.sendChat(translateCacheKey.text());
                              this.atomicBoolean.set(false);
                           });
                        } catch (Throwable e) {
                           ILogger logger = translate.getLogger();
                           logger.error("Error while trying to translate message", new Object[]{e});
                           RusherHackAPI.getNotificationManager().error("Error while trying to translate message!");
                           RusherHackAPI.schedule(() -> {
                              boolean flag2 = true;
                              this.atomicBoolean.set(true);
                              Globals.mc.player.connection.sendChat(text);
                              this.atomicBoolean.set(false);
                           });
                        }
                     }
                  );
            }
         }
      }
   }

   @Subscribe
   private void onChatCommand(EventChatCommand event) {
      if ((Boolean)this.sending.getValue() && (Boolean)this.privateMessages.getValue() && !this.atomicBoolean.get()) {
         if (!this.targetLanguage.getValue().equals(this.myLanguage.getValue())) {
            String str = event.getCommand().trim();
            String[] strings;
            String str2 = (strings = str.split(" "))[0].toLowerCase();
            if (ChatUtils.MESSAGE_COMMANDS.contains(str2)) {
               boolean flag = ChatUtils.REPLY_COMMANDS.contains(str2);
               if (strings.length >= (flag ? 2 : 3)) {
                  int n = 0;
                  int n2;
                  int n3 = n2 = 0;

                  while (true) {
                     byte b;
                     if (flag) {
                        b = 1;
                     } else {
                        b = 2;
                     }

                     if (n3 >= b) {
                        String str3 = str.substring(0, n);
                        String str4 = str.substring(n);
                        event.setCancelled(true);
                        if ((Boolean)this.notice2.getValue()) {
                           Globals.mc
                              .gui
                              .getChat()
                              .addMessage(
                                 Component.literal("Translating \"" + str4 + "\" to " + this.targetLanguage.getValue().getDisplayName())
                                    .withStyle(ChatFormatting.GRAY)
                              );
                        }

                        CryptoUtils.executorService2
                           .execute(
                              () -> {
                                 Translate translate = this;

                                 try {
                                    TranslateCacheKey translateCacheKey = translate.libreTranslate.getValue()
                                          && !((String)translate.uRL.getValue()).isBlank()
                                          && !((String)translate.token.getValue()).isBlank()
                                       ? translate.translateLibre(str4, translate.targetLanguage.getValue())
                                       : translate.translateRusherHack(str4, translate.targetLanguage.getValue());
                                    StringBuilder sb = new StringBuilder();
                                    sb.append(str3);
                                    sb.append(translateCacheKey.text());
                                    RusherHackAPI.schedule(() -> {
                                       boolean flag2 = true;
                                       this.atomicBoolean.set(true);
                                       Globals.mc.player.connection.sendCommand(sb.toString());
                                       this.atomicBoolean.set(false);
                                    });
                                 } catch (Throwable e) {
                                    ILogger logger = translate.getLogger();
                                    logger.error("Error while trying to translate message", new Object[]{e});
                                    RusherHackAPI.getNotificationManager().error("Error while trying to translate message!");
                                    RusherHackAPI.schedule(() -> {
                                       boolean flag3 = true;
                                       this.atomicBoolean.set(true);
                                       Globals.mc.player.connection.sendCommand(str4);
                                       this.atomicBoolean.set(false);
                                    });
                                 }
                              }
                           );
                        return;
                     }

                     String str5 = strings[n2];
                     int n4 = str5.length();
                     n2++;
                     n += n4 + 1;
                     n3 = n2;
                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onAddChat(EventAddChat event) {
      if ((Boolean)this.receiving.getValue() && !this.addingTranslatedMessage) {
         AtomicReference atomicReference;
         String str;
         String str2 = str = ChatUtils.stripFormatting(((Component)(atomicReference = new AtomicReference<>(event.getChatComponent())).get()).getString());
         PlayerMessage playerMessage;
         if ((playerMessage = PlayerMessage.parse(str2, true)) != null && playerMessage.getSender() != null) {
            if (!(playerMessage instanceof PlayerMessage$Whisper whisper && !(Boolean)this.privateMessages.getValue())) {
               if (playerMessage.getSender() == null || !playerMessage.getSender().equalsIgnoreCase(Globals.mc.getUser().getName())) {
                  String str3;
                  if ((str3 = playerMessage.getMessage()).length() > 2) {
                     if (!(Boolean)this.keepOriginal.getValue()) {
                        event.setCancelled(true);
                     }

                     CryptoUtils.executorService2
                        .execute(
                           () -> {
                              long l = 53762751968709L;

                              Translate translate;
                              label53: {
                                 label52: {
                                    try {
                                       TranslateCacheKey translateCacheKey = this.libreTranslate.getValue()
                                             && !((String)this.uRL.getValue()).isBlank()
                                             && !((String)this.token.getValue()).isBlank()
                                          ? this.translateLibre(str3, this.myLanguage.getValue())
                                          : this.translateRusherHack(str3, this.myLanguage.getValue());
                                       if (translateCacheKey.text2().equalsIgnoreCase(this.myLanguage.getValue().getLocale().getLanguage())) {
                                          if ((Boolean)this.keepOriginal.getValue()) {
                                             return;
                                          }
                                       } else {
                                          if (!str3.equalsIgnoreCase(translateCacheKey.text())) {
                                             Style style = Style.EMPTY
                                                .withColor(ChatFormatting.RED)
                                                .withHoverEvent(
                                                   new ShowText(Component.literal("Translated from: " + translateCacheKey.text2()).withStyle(ChatFormatting.GREEN))
                                                );
                                             long l2 = 8482663354034517012L ^ l;
                                             MutableComponent component;
                                             (component = Component.literal("[translated] ")).withStyle(style);
                                             MutableComponent component2 = Component.literal(str.substring(0, str.indexOf(str3)));
                                             if ((Boolean)this.notice.getValue()) {
                                                component2.append(component);
                                             }

                                             component2.append(translateCacheKey.text());
                                             if (playerMessage instanceof PlayerMessage$Whisper) {
                                                component2.setStyle(component2.getStyle().withColor(ChatFormatting.LIGHT_PURPLE));
                                             }

                                             atomicReference.set(component2);
                                             break label52;
                                          }

                                          if ((Boolean)this.keepOriginal.getValue()) {
                                             return;
                                          }
                                       }
                                    } catch (Throwable e) {
                                       ILogger logger = this.getLogger();
                                       logger.error("Error while trying to translate message", new Object[]{e});
                                       RusherHackAPI.getNotificationManager().error("Error while trying to translate message!");
                                       if ((Boolean)this.keepOriginal.getValue()) {
                                          return;
                                       }
                                    }

                                    translate = this;
                                    break label53;
                                 }

                                 translate = this;
                              }

                              translate.addingTranslatedMessage = true;
                              Globals.mc.gui.getChat().addMessage((Component)atomicReference.get());
                              this.addingTranslatedMessage = false;
                           }
                        );
                  }
               }
            }
         }
      }
   }

   public Translate() {
      super("Translate", "Translates messages in chat", ModuleCategory.CHAT);
      this.targetLanguage = new ModeSetting<>("Language", "The language to send your messages as", null);
      this.uRL = new StringSetting("URL", "The server URL", "https://libretranslate.com/");
      this.atomicBoolean = new AtomicBoolean(false);
      this.addingTranslatedMessage = false;
      this.sending.addSubSettings(this.notice2, this.targetLanguage);
      this.receiving.addSubSettings(this.notice, this.keepOriginal);
      this.libreTranslate.addSubSettings(this.uRL, this.token);
      this.registerSettings(this.myLanguage, this.sending, this.receiving, this.privateMessages, this.libreTranslate);

      try {
         for (Entry entry : WebUtils.sendGetRequest(URI.create("https://newauth.rusherhack.net/api/translate/languages"), WebUtils.ofJson(JsonObject.class))
            .body()
            .entrySet()) {
            Language language = new Language((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsString());
            this.myLanguage.addOption(language);
            this.targetLanguage.addOption(language);
            if (language.getLocale().getLanguage().equalsIgnoreCase(Locale.getDefault().getLanguage())) {
               this.myLanguage.setValue(language);
               this.targetLanguage.setValue(language);
            }
         }

         this.myLanguage.sort(Comparator.comparing(Language::getDisplayName));
         this.targetLanguage.sort(Comparator.comparing(Language::getDisplayName));
      } catch (Throwable e) {
         ILogger logger = this.getLogger();
         logger.error("Failed to load languages", new Object[]{e});
      }
   }

   private TranslateCacheKey translateRusherHack(String str, Language language) throws Exception {
      String str2 = new String(Files.readAllBytes(TranslateHelper.getUsernameFile().toPath()));
      String str3 = new String(Files.readAllBytes(TranslateHelper.getPasswordFile().toPath()));
      String str4 = str2 + ":" + str3;
      String str5 = Base64.getEncoder().encodeToString(str4.getBytes());
      HttpResponse httpResponse;
      if ((httpResponse = WebUtils.sendRequest(
               WebUtils.newFormPostRequest(
                     URI.create("https://newauth.rusherhack.net/api/translate"),
                     WebUtils$FormBuilder.create().add("source_text", str).add("target_language", language.getName())
                  )
                  .header("Authorization", "Basic " + str5)
                  .build(),
               BodyHandlers.ofString()
            ))
            .statusCode()
         == 202) {
         return new TranslateCacheKey(str, "unknown");
      }

      if (httpResponse.statusCode() != 200 && httpResponse.statusCode() != 201) {
         throw new Exception("Unexpected response: " + httpResponse.statusCode());
      }

      JsonObject json = (JsonObject)JsonConfiguration.GSON.fromJson((String)httpResponse.body(), JsonObject.class);
      String str6 = json.get("target_text").getAsString();
      String str7 = json.get("source_language").getAsString();
      return new TranslateCacheKey(str6, str7);
   }
}
