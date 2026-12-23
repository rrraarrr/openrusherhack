package org.rusherhack.client.impl.command;
import java.io.File;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.Util;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.config.Configuration;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class OpenfolderCommand extends Command {
   @CommandExecutor
   @CommandExecutor$Argument("subfolder")
   private String openFolder(Optional<String> opt) {
      long l = 70351216971970L;
      if (opt.isEmpty()) {
         Util.getPlatform().openFile(RusherHackClient.file2);
         return "Opened folder";
      }

      Iterator it = Set.of(
            new File(RusherHackClient.file2, (String)opt.get()),
            Configuration.CONFIG_DIRECTORY.resolve((String)opt.get()).toFile(),
            new File(Globals.mc.gameDirectory, (String)opt.get())
         )
         .iterator();

      while (it.hasNext()) {
         File file;
         if ((file = (File)it.next()).exists() && file.isDirectory()) {
            Util.getPlatform().openFile(file);
            long l2 = 5475814581757670407L ^ l;
            return "Opened folder";
         }
      }

      return "Folder does not exist";
   }

   public OpenfolderCommand() {
      super("openfolder", "Opens a folder to the rusherhack directory");
      this.addAliases(new String[]{"folder"});
   }
}
