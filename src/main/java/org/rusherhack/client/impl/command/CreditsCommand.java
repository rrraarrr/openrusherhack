package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.client.Background;
import org.rusherhack.client.impl.module.world.NewChunks;

import java.net.URI;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.OpenUrl;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class CreditsCommand extends Command {
   private final Component[] components;

   public CreditsCommand() {
      super("credits", "Get a list of contributors and their contributions");
      Component[] components2 = new Component[]{
         Component.literal("John200410 - Founder / CEO / Developer")
            .withStyle(Style.EMPTY.withColor(65535).withClickEvent(new OpenUrl(URI.create("https://github.com/John200410")))),
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null
      };
      components2[1] = Component.literal("historian - Contributor")
         .withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create("https://github.com/FluorideHistorian"))));
      components2[2] = Component.literal("charlie353535 - Background Particles")
         .withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create("https://github.com/charlie353535"))));
      components2[3] = Component.literal("jagrosh - DiscordIPC")
         .withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create("https://github.com/jagrosh/DiscordIPC"))));
      components2[4] = Component.literal("Experience.Monks - Gaussian Blur GLSL shader")
         .withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create("https://github.com/Experience-Monks/glsl-fast-gaussian-blur"))));
      components2[5] = Component.literal("Shadow_Fiend - 3d Line shader")
         .withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create("https://github.com/h1tm4nqq"))));
      components2[6] = Component.literal("etianl - Discovery of NewChunks Palette mode")
         .withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create("https://github.com/etianl"))));
      components2[7] = Component.literal("rfresh - Help with NewChunks Palette mode")
         .withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create("https://github.com/rfresh2/"))));
      components2[8] = Component.literal("weisJ - JSVG SVG rasterizer")
         .withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create("https://github.com/weisJ/jsvg"))));
      this.components = components2;
      String[] strings = new String[]{"contributors", null, null, null, null, null};
      strings[1] = "contributions";
      strings[2] = "author";
      strings[3] = "authors";
      strings[4] = "credit";
      strings[5] = "cred";
      this.addAliases(strings);
   }

   @CommandExecutor
   public Component showCredits() {
      MutableComponent component = Component.literal("Credits: ");
      Component[] components2 = this.components;
      int n = this.components.length;

      for (int i = 0; i < n; ) {
         Component component2 = components2[i];
         component.append("\n  ");
         i++;
         component.append(component2);
      }

      component.append("\n\n");
      component.append("Special thanks to the support team for their incredible customer service");
      return component;
   }
}
