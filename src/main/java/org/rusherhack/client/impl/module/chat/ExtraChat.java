package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.util.ExtraChatImageCache;
import org.rusherhack.client.impl.module.client.Background;
import org.rusherhack.client.impl.module.client.CustomFont;
import org.rusherhack.client.impl.module.client.Windows;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.MatchResult;
import javax.imageio.ImageIO;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.TextComponentSink;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.client.IMixinMinecraft;
import org.rusherhack.client.api.accessors.gui.IMixinChatComponent;
import org.rusherhack.client.api.accessors.packet.IMixinClientboundSystemChatPacket;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.chat.EventAddChat;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.render.EventRenderScreen;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.WebUtils;
import org.rusherhack.client.api.utils.objects.PlayerMessage;
import org.rusherhack.client.api.utils.objects.PlayerRelation;
import org.rusherhack.client.impl.events.game.render.EventRenderChat;
import org.rusherhack.client.impl.events.game.render.EventRenderChatLine;
import org.rusherhack.client.impl.events.game.render.EventRenderChatMessage;
import org.rusherhack.client.impl.render.CustomFontRenderer;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class ExtraChat extends ToggleableModule {
   private final BindSetting enlarge = new BindSetting("Enlarge", new KeyboardKey(340));
   private final BooleanSetting customFont = new BooleanSetting("CustomFont", false);
   private final BooleanSetting sound = new BooleanSetting("Sound", true);
   private final BooleanSetting bold = new BooleanSetting("Bold", false);
   private final HashSet<String> hashSet;
   private final BooleanSetting italic = new BooleanSetting("Italic", true);
   private final BooleanSetting nameProtect = new BooleanSetting("NameProtect", "Redact your name from game-chat", false);
   private final EnumSetting<ExtraChatAnimations> animations = new EnumSetting<>("Animations", "Animate the entry of new chat messages", ExtraChatAnimations.OFF);
   private final BooleanSetting background = new BooleanSetting("Background", "Toggle the chat background", true);
   public final BooleanSetting preserve = new BooleanSetting("Preserve", "Don't delete game chat when you leave a server", true);
   private final BooleanSetting mentions = new BooleanSetting("Mentions", false);
   public static final int PLAYER_HEAD_OFFSET = 14;
   private final ColorSetting color = new ColorSetting("Color", Color.RED).setAlphaAllowed(false);
   private final NumberSetting<Integer> length = new NumberSetting<>("Length", "How long the animation should play for", 150, 0, 500).setVisibility(() -> this.animations.getValue() != ExtraChatAnimations.OFF);
   private final BooleanSetting self = new BooleanSetting("Self", true);
   private final BooleanSetting backgroundSetting = new BooleanSetting("Background", false);
   private final NumberSetting<Float> size = new NumberSetting<>("Size", 1.0F, 0.1F, 3.0F);
   private Line line;
   private final BooleanSetting booleanSetting;
   private final Queue<Runnable> runnableQueue;
   private final BooleanSetting imagePreview;
   private final BooleanSetting friendColor = new BooleanSetting("FriendColor", "Use the global Friend color", true);
   private final BooleanSetting highlight = new BooleanSetting("Highlight", false);
   private final AtomicBoolean atomicBoolean;
   private final HashMap<Line, ExtraChatImageCache> lineMap;
   private final Animation animation;
   private final BooleanSetting underline = new BooleanSetting("Underline", false);
   private boolean pendingMentionSound;
   public final NumberSetting<Integer> maxLines;
   private final BooleanSetting friends = new BooleanSetting("Friends", true);
   public static ExtraChat INSTANCE;
   private final BooleanSetting text = new BooleanSetting("Text", true);
   private final BooleanSetting stripBlankLines = new BooleanSetting("StripBlankLines", false);
   public final BooleanSetting playerHeads = new BooleanSetting("PlayerHeads", "Render head of the sender's skin", true);
   private final BooleanSetting ignoreSelfMsgs = new BooleanSetting("IgnoreSelfMsgs", true);

   public ExtraChat() {
      super("ExtraChat", "Modify the game chat", ModuleCategory.CHAT);
      Integer n = 1000;
      this.maxLines = new NumberSetting<>("MaxLines", "Change the maximum amount of lines that the game chat can have before deleting them", n, 1, 5000);
      this.imagePreview = new BooleanSetting("ImagePreview", "Preview images posted in chat", false).onChange(a -> {
         if (a && Globals.mc.level != null) {
            ChatUtils.print("WARNING! ExtraChat ImagePreview will expose your IP address to image hosts.");
            ChatUtils.print("Please run the command to confirm: " + RusherHackClient.rusherHackClient.getClientCommandManager().getPrefix() + "extrachat imagepreview.confirm true");
         }
      });
      BooleanSetting setting = new BooleanSetting("Confirm", "Confirm that this setting can expose your IP address", false);
      this.booleanSetting = setting.setHidden(true);
      this.animation = new Animation(Easing.LINEAR, 500L);
      this.hashSet = new HashSet<>();
      this.pendingMentionSound = false;
      this.atomicBoolean = new AtomicBoolean(false);
      this.runnableQueue = new LinkedList<>();
      this.lineMap = new HashMap<>();
      this.line = null;
      INSTANCE = this;
      this.length.onChange(this.animation::setDuration);
      this.text.addSubSettings(this.bold, this.italic, this.underline);
      this.highlight.addSubSettings(this.text, this.backgroundSetting, this.color, this.friendColor);
      this.mentions.addSubSettings(this.self, this.friends, this.highlight, this.sound, this.ignoreSelfMsgs);
      this.imagePreview.addSubSettings(this.booleanSetting, this.size, this.enlarge);
      this.registerSettings(this.maxLines, this.playerHeads, this.preserve, this.background, this.customFont, this.animations, this.length, this.mentions, this.nameProtect, this.stripBlankLines, this.imagePreview);
   }

   private void downloadImageAsync(Line line2, String str) {
      CryptoUtils.executorService2
         .execute(
            () -> {

               try {
                  BufferedImage image;
                  if ((
                        image = ImageIO.read(
                           WebUtils.sendRequest(
                                 WebUtils.newRequestBuilder(URI.create(str))
                                    .header(
                                       "User-Agent",
                                       "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/98.0.4758.102 Safari/537.36"
                                    )
                                    .build(),
                                 BodyHandlers.ofInputStream()
                              )
                              .body()
                        )
                     )
                     == null) {
                     throw new Exception("image is null");
                  }

                  NativeImage image2 = new NativeImage(Format.RGBA, image.getWidth(), image.getHeight(), false);

                  int n;
                  int n2;
                  for (n = 0; n < image.getWidth(); n++) {
                     for (n2 = 0; n2 < image.getHeight(); ) {
                        int n3 = image.getRGB(n, n2);
                        image2.setPixel(n, n2++, n3);
                     }
                  }

                  this.runnableQueue.add(() -> {
                     if (this.lineMap.containsKey(line2)) {
                        this.lineMap.get(line2).uploadImage(image2);
                        image2.close();
                     }
                  });
               } catch (Throwable e) {
                  this.lineMap.get(line2).uploadImage(null);
                  this.getLogger().warn("Unable to load image: " + str);
               }
            }
         );
   }

   @Subscribe(stage = Stage.ALL)
   private void onRenderChat(EventRenderChat event) {
      this.atomicBoolean.set(event.getStage().equals(Stage.PRE));
      if (event.getStage().equals(Stage.PRE)) {
         this.line = null;
      }
   }

   @Subscribe
   private void onRenderChatLine(EventRenderChatLine event) {
      if (!this.animations.getValue().equals(ExtraChatAnimations.OFF)) {
         event.getChatGraphicsAccess().updatePose(a -> this.applySlideAnimation(event.getLine(), a));
      } else {
         event.getChatGraphicsAccess().updatePose(a2 -> a2.translate(0.0F, 0.0F));
      }

      TextComponentSink textComponentSink = new TextComponentSink(-1);
      event.getLine().content().accept(textComponentSink);
      String str;
      String str2 = str = textComponentSink.getText();
      String str3 = PlayerMessage.parse(str2, true).getSender();
      if ((Boolean)this.playerHeads.getValue()) {
         event.getChatGraphicsAccess().updatePose(a3 -> a3.translate(14.0F, 0.0F));
         PlayerInfo playerInfo;
         if (str3 != null && (playerInfo = Globals.mc.player.connection.getPlayerInfo(str3)) != null) {
            PlayerFaceRenderer.draw(event.getGuiGraphics(), playerInfo.getSkin(), event.getX() - 14, event.getY(), 8);
         }
      }

      if ((Boolean)this.mentions.getValue() && (Boolean)this.highlight.getValue() && (Boolean)this.backgroundSetting.getValue()) {
         CustomFontRenderer customFontRenderer = this.customFont.getValue() ? CustomFontRenderer.DEFAULT : CustomFontRenderer.ALT;
         String name = Globals.mc.player.getName().getString();
         if ((Boolean)this.ignoreSelfMsgs.getValue() && str3 != null && str3.equalsIgnoreCase(name)) {
            return;
         }

         String[] strings = str.split(" ");
         int x = event.getX();
         int n = strings.length;

         for (int i = 0; i < n; ) {
            String str4 = strings[i];
            double d = customFontRenderer.getStringWidth(str4);
            String str5 = str4.replace("<", "").replace(">", "");
            if (this.hashSet.contains(str5.toLowerCase())) {
               int n2 = this.friendColor.getValue() && !str5.equalsIgnoreCase(name) ? ColorsModule.INSTANCE.friends.getValueRGB() : this.color.getValueRGB();
               ChatGraphicsAccess chatGraphicsAccess = event.getChatGraphicsAccess();
               int n3 = x - 1;
               int y = event.getY();
               y -= 1;
               int n4 = x + (int)d;
               chatGraphicsAccess.fill(
                  n3,
                  y,
                  n4 + 1,
                  event.getY() + (int)customFontRenderer.getFontHeight(),
                  ColorUtils.transparency(n2, ColorUtils.getRGBA(event.getColor())[3])
               );
            }

            double d2 = d + customFontRenderer.getStringWidth(" ");
            i++;
            x += (int)d2;
         }
      }
   }

   @Subscribe(priority = 700)
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSystemChatPacket) {
         ClientboundSystemChatPacket packet2;
         Component component = (packet2 = (ClientboundSystemChatPacket)packet).content();
         IMixinClientboundSystemChatPacket clientboundSystemChatPacket = (IMixinClientboundSystemChatPacket)receive.getPacket();
         if ((Boolean)this.stripBlankLines.getValue() && component.getString().contains("\n")) {
            MutableComponent component2 = Component.empty();
            component.visit((a, b) -> {
               String str = b;
               String str2 = str.replace("\n", "");
               component2.append(Component.literal(str2).withStyle(a));
               return Optional.empty();
            }, Style.EMPTY);
            clientboundSystemChatPacket.setContent(component2);
         }
      }
   }

   @Subscribe
   private void onAddChat(EventAddChat event) {
      String str = Globals.mc.player != null ? Globals.mc.player.getName().getString() : "Player";
      MutableComponent component = Component.empty();
      MutableComponent component2;
      PlayerMessage playerMessage = PlayerMessage.parse(ChatUtils.stripFormatting((component2 = event.getChatComponent().copy()).getString()), false);
      Style style = Style.EMPTY
         .withColor(this.backgroundSetting.getValue() ? -1 : this.color.getValueRGB())
         .withBold((Boolean)this.bold.getValue())
         .withItalic((Boolean)this.italic.getValue())
         .withUnderlined((Boolean)this.underline.getValue());
      component2.visit((a, b) -> {
         if ((Boolean)this.nameProtect.getValue() && b.toLowerCase().contains(str.toLowerCase())) {
            b = b.replaceAll("(?i)" + str, "REDACTED");
         }

         if ((Boolean)this.mentions.getValue() && (!(Boolean)this.ignoreSelfMsgs.getValue() || playerMessage.getSender() == null || !playerMessage.getSender().equalsIgnoreCase(str))) {
            String str2 = b;
            int n = 0;
            int n2 = 0;
            String[] strings = b.split(" ");

            for (int i = 0; i < strings.length; i++) {
               String str3 = strings[i];
               int n3 = n2;
               int n4 = str3.length();
               n2 += n4 + 1;
               if (this.hashSet.contains(str3.toLowerCase())) {
                  boolean flag = !str3.equalsIgnoreCase(str);

                  if ((Boolean)this.sound.getValue()) {
                     this.pendingMentionSound = true;
                  }

                  if ((Boolean)this.highlight.getValue() && (Boolean)this.text.getValue()) {
                     component.append(Component.literal(str2.substring(n, n3)).withStyle(a));
                     Style style2 = this.friendColor.getValue() && !this.backgroundSetting.getValue() && flag ? style.withColor(ColorsModule.INSTANCE.friends.getValueRGB()) : style;
                     int n5 = strings.length;
                     component.append(Component.literal(str3 + (i == n5 - 1 ? "" : " ")).withStyle(a).withStyle(style2));
                     b = str2.substring(Math.min(str2.length(), n2));
                     n = n2;
                  }
               }
            }
         }

         component.append(Component.literal(b).withStyle(a));
         return Optional.empty();
      }, Style.EMPTY);
      event.setChatComponent(component);
      this.animation.restart().play();
   }

   @Subscribe(stage = Stage.POST)
   private void onRenderScreen(EventRenderScreen event) {
      Screen screen = event.getScreen();
      if ((Boolean)this.imagePreview.getValue() && (Boolean)this.booleanSetting.getValue() && screen instanceof ChatScreen) {
         double mouseX = event.getMouseX();
         double mouseY = event.getMouseY();
         Line line2 = this.line;
         if (this.line == null) {
            return;
         }

         if (!this.lineMap.containsKey(line2)) {
            TextComponentSink textComponentSink = new TextComponentSink(-1);
            line2.content().accept(textComponentSink);
            String text2 = textComponentSink.getText();
            Optional opt = WebUtils.URL_PATTERN.matcher(text2).results().findFirst();
            if (opt.isEmpty()) {
               return;
            }

            String str;
            if (!(str = ((MatchResult)opt.get()).group()).toLowerCase().startsWith("http")) {
               return;
            }

            if (!str.toLowerCase().endsWith(".jpg") && !str.toLowerCase().endsWith(".jpeg") && !str.toLowerCase().endsWith(".png")) {
               return;
            }

            this.lineMap.put(line2, new ExtraChatImageCache());
            this.downloadImageAsync(line2, str);
            return;
         }

         ExtraChatImageCache extraChatImageCache;
         if ((extraChatImageCache = this.lineMap.get(line2)).failed) {
            event.getGraphics().drawString(Globals.mc.font, "Failed to load image", (int)(mouseX + 10.0), (int)(mouseY + 10.0), Color.RED.getRGB());
            return;
         }

         if (extraChatImageCache.getIdentifier() == null) {
            event.getGraphics().drawString(Globals.mc.font, "Loading image...", (int)(mouseX + 10.0), (int)(mouseY + 10.0), Color.WHITE.getRGB());
            return;
         }

         double d = 2.0 / Globals.mc.options.guiScale().get().intValue() * (Globals.mc.getWindow().getWidth() / 1080.0);
         double d2 = 20000.0 * d;
         byte b;
         if (((IKey)this.enlarge.getValue()).isKeyDown()) {
            b = 4;
         } else {
            b = 1;
         }

         double d3 = d2 * b * this.size.getValue().floatValue();
         double d4 = (int)Math.sqrt((float)extraChatImageCache.getWidth() / extraChatImageCache.getHeight() * d3);
         double d5 = d3 / d4;
         int n = (int)d4;
         int n2 = (int)(d5 - (n - d4));
         event.getGraphics()
            .blit(RenderPipelines.GUI_TEXTURED, extraChatImageCache.getIdentifier(), (int)(mouseX + 10.0), (int)(mouseY + 10.0) - n2, 0.0F, 0.0F, n, n2, n, n2);
      }
   }

   private int getLineHeight() {
      return (int)(9.0 * (Globals.mc.options.chatLineSpacing().get() + 1.0));
   }

   private void applySlideAnimation(Line line2, Matrix3x2f matrix3x2f) {
      int n = this.getLineHeight();
      int n2 = Mth.ceil(ChatComponent.getWidth(Globals.mc.options.chatWidth().get()) / Globals.mc.options.chatScale().get());
      int n3 = Globals.mc.gui.getGuiTicks() - line2.addedTime();
      switch ((ExtraChatAnimations)this.animations.getValue()) {
         case SLIDE_UP:
            if (((IMixinChatComponent)Globals.mc.gui.getChat()).getChatScrollbarPos() == 0) {
               matrix3x2f.translate(0.0F, (float)(n - n * this.animation.get()));
               return;
            }
            break;
         case SLIDE_RIGHT:
            matrix3x2f.translate(
               -n2
                  + n2
                     * Math.min(
                        (n3 + ((IMixinMinecraft)Globals.mc).getTimer().getGameTimeDeltaPartialTick(false)) * 50.0F / this.length.getValue().intValue(), 1.0F
                     ),
               0.0F
            );
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      this.lineMap.entrySet().removeIf(a -> {
         if (System.currentTimeMillis() - a.getValue().lastUploadTime > TimeUnit.MINUTES.toMillis(5L)) {
            a.getValue().close();
            return true;
         } else {
            return false;
         }
      });
      if (!this.runnableQueue.isEmpty()) {
         this.runnableQueue.poll().run();
      }
   }

   @Subscribe
   private void onUpdate2(EventUpdate event) {
      if (this.pendingMentionSound) {
         Globals.mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
         this.pendingMentionSound = false;
      }

      if ((Boolean)this.mentions.getValue()) {
         this.hashSet.clear();
         if ((Boolean)this.self.getValue()) {
            this.hashSet.add(Globals.mc.getUser().getName().toLowerCase());
         }

         if ((Boolean)this.friends.getValue()) {
            Iterator it = RusherHackClient.rusherHackClient.getRelationManager().getFriends().iterator();

            while (it.hasNext()) {
               PlayerRelation playerRelation = (PlayerRelation)it.next();
               this.hashSet.add(playerRelation.username().toLowerCase());
            }
         }
      }
   }

   public Font getChatFont(Font font) {
      return this.isToggled() && this.customFont.getValue() && this.atomicBoolean.get() ? CustomFontRenderer.DEFAULT.getActiveFont() : font;
   }

   @Subscribe
   private void onRenderChatMessage(EventRenderChatMessage event) {
      Matrix3x2fStack pose = event.getGuiGraphics().pose();
      if ((Boolean)this.playerHeads.getValue()) {
         event.setX2(event.getX2() + 14);
      }

      if ((Boolean)this.imagePreview.getValue() && (Boolean)this.booleanSetting.getValue() && Globals.mc.screen instanceof ChatScreen) {
         int n = (int)(Globals.mc.mouseHandler.xpos() * Globals.mc.getWindow().getGuiScaledWidth() / Globals.mc.getWindow().getScreenWidth());
         int n2 = (int)(Globals.mc.mouseHandler.ypos() * Globals.mc.getWindow().getGuiScaledHeight() / Globals.mc.getWindow().getScreenHeight());
         if (n >= event.getX1() && n <= event.getX2() && n2 >= event.getY1() && n2 <= event.getY2() + this.getLineHeight()) {
            this.line = event.getLine();
         }
      }

      if (!(Boolean)this.background.getValue()) {
         event.setCancelled(true);
      } else {
         if (!this.animations.getValue().equals(ExtraChatAnimations.OFF)) {
            this.applySlideAnimation(event.getLine(), pose);
         }
      }
   }
}
