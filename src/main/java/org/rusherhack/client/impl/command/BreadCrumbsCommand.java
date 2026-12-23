package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.util.BreadCrumbPoint;
import org.rusherhack.client.impl.module.render.BreadCrumbs;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.logging.ILogger;

public final class BreadCrumbsCommand extends ModuleCommand {
   public final BreadCrumbs breadCrumbs;

   @CommandExecutor(subCommand = "save")
   @CommandExecutor$Argument("name")
   private String save(Optional<String> opt) {
      long l = 65870704028209L;
      String str = opt.orElse(String.valueOf(System.currentTimeMillis())) + ".txt";
      String str2 = "";
      File file = new File(BreadCrumbs.file, str);
      if (!BreadCrumbs.file.exists()) {
         BreadCrumbs.file.mkdirs();
      }

      try {
         FileWriter fileWriter = new FileWriter(file, true);

         String str3;
         try {
            for (Iterator it = this.breadCrumbs.breadCrumbPointList.iterator(); it.hasNext(); ) {
               BreadCrumbPoint breadCrumbPoint = (BreadCrumbPoint)it.next();
               fileWriter.write(breadCrumbPoint.toText() + System.lineSeparator());
            }

            fileWriter.flush();
            fileWriter.close();
            str3 = "Saved Breadcrumbs to " + str;
         } catch (Throwable e) {
            Throwable t;
            label30: {
               try {
                  fileWriter.close();
               } catch (Throwable e2) {
                  t = e2;
                  break label30;
               }

               t = e;
               if (str2 != null) {
                  throw e;
               }
            }

            Throwable t2 = t;
            e.addSuppressed(t2);
            throw e;
         }

         fileWriter.close();
         return str3;
      } catch (IOException e3) {
         ILogger logger = this.breadCrumbs.getLogger();
         logger.error("Failed to save Breadcrumbs", new Object[]{e3});
         long l2 = 4850189170336935623L ^ l;
         return "Failed to save Breadcrumbs";
      }
   }

   public BreadCrumbsCommand(BreadCrumbs breadCrumbs2, IModule module) {
      super(module);
      this.breadCrumbs = breadCrumbs2;
   }

   @CommandExecutor(subCommand = "load")
   @CommandExecutor$Argument("name")
   private String load(String str) {
      long l = 135836326320293L;
      String str2 = str + ".txt";
      File file;
      if (!(file = new File(BreadCrumbs.file, str2)).exists()) {
         return "File does not exist";
      }

      try {
         Iterator it = Files.readAllLines(file.toPath()).iterator();

         while (it.hasNext()) {
            String[] strings;
            if ((strings = ((String)it.next()).split(":")).length != 4) {
            } else {
               ResourceKey key;
               String[] strings2;
               if (strings[0].contains("end")) {
                  key = Level.END;
                  strings2 = strings;
               } else if (strings[0].contains("nether")) {
                  key = Level.NETHER;
                  strings2 = strings;
               } else {
                  key = Level.OVERWORLD;
                  strings2 = strings;
               }

               double d = Double.parseDouble(strings2[1]);
               double d2 = Double.parseDouble(strings[2]);
               double d3 = Double.parseDouble(strings[3]);
               this.breadCrumbs.breadCrumbPointList.add(new BreadCrumbPoint(key, new Vec3(d, d2, d3)));
            }
         }

         return "Loaded Breadcrumbs from " + str2;
      } catch (IOException e) {
         ILogger logger = this.breadCrumbs.getLogger();
         logger.error("Failed to load Breadcrumbs", new Object[]{e});
         long l2 = 8498120857989263996L ^ l;
         return "Failed to load Breadcrumbs";
      }
   }
}
