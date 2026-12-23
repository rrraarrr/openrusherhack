package org.rusherhack.client.impl.module.chat;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.chat.EventAddChat;
import org.rusherhack.client.api.events.client.chat.EventChatCommand;
import org.rusherhack.client.api.events.client.chat.EventChatMessage;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.objects.PlayerMessage;
import org.rusherhack.client.api.utils.objects.PlayerMessage$Whisper;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class RusherCrypt extends ToggleableModule {
   private final SecureRandom secureRandom;
   private final BooleanSetting encrypt = new BooleanSetting("Encrypt", true);
   private static final int IV_LENGTH = 12;
   private final BooleanSetting decrypt = new BooleanSetting("Decrypt", true);
   private final BooleanSetting privateMessages = new BooleanSetting("Private Messages", "Encrypt and decrypt private messages", true);
   private static final int INFLATE_BUFFER_SIZE = 256;
   private final StringSetting key = new StringSetting("Key", "rusherhack");
   private static final int GCM_TAG_BITS = 128;
   private final NumberSetting<Integer> maxLength = new NumberSetting<>("Max Length", "Maximum encrypted chat length to send", 256, 64, 256);
   private final AtomicBoolean atomicBoolean;
   private final BooleanSetting notice = new BooleanSetting("Notice", "Show a local warning when encrypted text is too long", true);

   private String encryptMessage(String str) throws Exception {
      long l = 61135617835862L;
      byte[] bytes;
      byte[] bytes2;
      boolean flag = (bytes = compress(bytes2 = str.getBytes(StandardCharsets.UTF_8))).length < bytes2.length;

      boolean flag2 = (boolean)flag;
      byte[] bytes3 = flag2 ? bytes : bytes2;
      byte[] bytes4 = new byte[12];
      long l2 = 7296043633668143455L ^ l;
      this.secureRandom.nextBytes(bytes4);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(1, this.deriveKey(), new GCMParameterSpec(128, bytes4));
      byte[] bytes5 = cipher.doFinal(bytes3);
      ByteBuffer byteBuffer = ByteBuffer.allocate(2 + bytes4.length + bytes5.length);
      byteBuffer.put((byte)1);
      byte b;
      if (flag2) {
         b = 1;
      } else {
         b = 0;
      }

      byteBuffer.put(b);
      byteBuffer.put(bytes4);
      byteBuffer.put(bytes5);
      return "=RH=" + Base64.getUrlEncoder().withoutPadding().encodeToString(byteBuffer.array());
   }

   private String tryEncrypt(String str) {
      if (!((String)this.key.getValue()).isBlank() && !str.isBlank()) {
         try {
            String str2;
            if ((str2 = this.encryptMessage(str)).length() > this.maxLength.getValue()) {
               if ((Boolean)this.notice.getValue()) {
                  ChatUtils.print(
                     "Encrypted message is too long for chat: " + str2.length() + "/" + this.maxLength.getValue(), Style.EMPTY.withColor(ChatFormatting.RED)
                  );
               }

               return null;
            } else {
               return str2;
            }
         } catch (Throwable e) {
            ILogger logger = this.getLogger();
            logger.error("Failed to encrypt chat message", new Object[]{e});
            if ((Boolean)this.notice.getValue()) {
               ChatUtils.print("Failed to encrypt chat message", Style.EMPTY.withColor(ChatFormatting.RED));
            }

            return null;
         }
      } else {
         return null;
      }
   }

   @Subscribe
   private void onAddChat(EventAddChat event) {
      if ((Boolean)this.decrypt.getValue()) {
         int n;
         String str;
         if ((n = (str = ChatFormatting.stripFormatting(event.getChatComponent().getString())).indexOf("=RH=")) != -1) {
            PlayerMessage playerMessage;
            if (!((playerMessage = PlayerMessage.parse(str, false)) instanceof PlayerMessage$Whisper) || (Boolean)this.privateMessages.getValue()) {
               String str2 = str.substring(n).split(" ", 2)[0];
               String str3;
               if ((str3 = this.tryDecrypt(str2)) != null) {
                  MutableComponent component = Component.literal(str.substring(0, n));
                  component.append(Component.literal("[decrypted] ").withStyle(ChatFormatting.GREEN));
                  component.append(Component.literal(str3));
                  if (playerMessage instanceof PlayerMessage$Whisper) {
                     component.withStyle(ChatFormatting.LIGHT_PURPLE);
                  }

                  event.setChatComponent(component);
               }
            }
         }
      }
   }

   private String tryDecrypt(String str) {
      if (((String)this.key.getValue()).isBlank()) {
         return null;
      }

      try {
         return this.decrypt(str);
      } catch (Throwable e) {
         return null;
      }
   }

   private static byte[] compress(byte[] bytes) throws Exception {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      Object obj = null;
      DeflaterOutputStream deflaterOutputStream = new DeflaterOutputStream(byteArrayOutputStream);

      try {
         deflaterOutputStream.write(bytes);
      } catch (Throwable e) {
         Throwable t;
         label20: {
            try {
               deflaterOutputStream.close();
            } catch (Throwable e2) {
               t = e2;
               break label20;
            }

            t = e;
            if (obj == null) {
               throw e;
            }
         }

         Throwable t2 = t;
         e.addSuppressed(t2);
         throw e;
      }

      deflaterOutputStream.close();
      return byteArrayOutputStream.toByteArray();
   }

   private String decrypt(String str) throws Exception {
      if (!str.startsWith("=RH=")) {
         throw new IllegalArgumentException("Missing prefix");
      }

      byte[] bytes;
      if ((bytes = Base64.getUrlDecoder().decode(str.substring("=RH=".length()))).length <= 14) {
         throw new IllegalArgumentException("Invalid payload");
      }

      int n;
      ByteBuffer byteBuffer;
      int n2 = n = Byte.toUnsignedInt((byteBuffer = ByteBuffer.wrap(bytes)).get());
      if (n2 != 1) {
         throw new IllegalArgumentException("Unsupported version: " + n);
      }

      byte b = byteBuffer.get();
      byte[] bytes2;
      byteBuffer.get(bytes2 = new byte[12]);
      byte[] bytes3;
      byteBuffer.get(bytes3 = new byte[byteBuffer.remaining()]);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(2, this.deriveKey(), new GCMParameterSpec(128, bytes2));
      byte[] bytes4 = cipher.doFinal(bytes3);
      byte[] bytes5 = (b & 1) != 0 ? decompress(bytes4) : bytes4;
      return new String(bytes5, StandardCharsets.UTF_8);
   }

   @Subscribe
   private void onChatCommand(EventChatCommand event) {
      if ((Boolean)this.encrypt.getValue() && (Boolean)this.privateMessages.getValue() && !this.atomicBoolean.get()) {
         String str;
         String[] strings;
         if ((strings = (str = event.getCommand().trim()).split(" ")).length != 0) {
            String str2 = strings[0].toLowerCase();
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
                        String str3;
                        if ((str3 = this.tryEncrypt(str.substring(n))) == null) {
                           event.setCancelled(true);
                           return;
                        }

                        event.setCancelled(true);
                        String str4;
                        if ((str4 = str.substring(0, n) + str3).length() > this.maxLength.getValue()) {
                           if ((Boolean)this.notice.getValue()) {
                              ChatUtils.print(
                                 "Encrypted command is too long for chat: " + str4.length() + "/" + this.maxLength.getValue(),
                                 Style.EMPTY.withColor(ChatFormatting.RED)
                              );
                           }

                           return;
                        }

                        this.atomicBoolean.set(true);
                        Globals.mc.player.connection.sendCommand(str4);
                        this.atomicBoolean.set(false);
                        return;
                     }

                     int n4 = strings[n2].length();
                     n2++;
                     n += n4 + 1;
                     n3 = n2;
                  }
               }
            }
         }
      }
   }

   @Override
   public String getMetadata() {
      if ((Boolean)this.encrypt.getValue() && (Boolean)this.decrypt.getValue()) {
         return "Encrypt, Decrypt";
      } else {
         return this.encrypt.getValue() ? "Encrypt" : "Decrypt";
      }
   }

   private boolean shouldSkipEncryption(String str) {
      if (!str.startsWith("=RH=") && !str.startsWith("!") && !str.startsWith("#") && !str.startsWith(".")) {
         return false;
      }

      return true;
   }

   @Subscribe
   private void onChatMessage(EventChatMessage event) {
      if ((Boolean)this.encrypt.getValue() && !this.atomicBoolean.get()) {
         String text = event.getMessage();
         if (!this.shouldSkipEncryption(text)) {
            String str;
            if ((str = this.tryEncrypt(text)) != null) {
               event.setMessage(str);
            } else {
               event.setCancelled(true);
            }
         }
      }
   }

   private static byte[] decompress(byte[] bytes) throws Exception {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      Object obj = null;
      InflaterInputStream inflaterInputStream = new InflaterInputStream(new ByteArrayInputStream(bytes));

      try {
         byte[] bytes2 = new byte[256];

         int n;
         while ((n = inflaterInputStream.read(bytes2)) != -1) {
            int n2 = n;
            byte b = 0;
            byteArrayOutputStream.write(bytes2, b, n2);
         }
      } catch (Throwable e) {
         Throwable t;
         label22: {
            try {
               inflaterInputStream.close();
            } catch (Throwable e2) {
               t = e2;
               break label22;
            }

            t = e;
            if (obj == null) {
               throw e;
            }
         }

         Throwable t2 = t;
         e.addSuppressed(t2);
         throw e;
      }

      inflaterInputStream.close();
      return byteArrayOutputStream.toByteArray();
   }

   public RusherCrypt() {
      super("RusherCrypt", "Encrypt your chat messages so that they can only be viewed by users with the key", ModuleCategory.CHAT);
      this.atomicBoolean = new AtomicBoolean(false);
      this.secureRandom = new SecureRandom();
      this.encrypt.addSubSettings(this.privateMessages, this.notice, this.maxLength);
      this.registerSettings(this.key, this.encrypt, this.decrypt);
   }

   private SecretKeySpec deriveKey() throws Exception {
      byte[] bytes = MessageDigest.getInstance("SHA-256").digest(((String)this.key.getValue()).getBytes(StandardCharsets.UTF_8));
      return new SecretKeySpec(bytes, "AES");
   }
}
