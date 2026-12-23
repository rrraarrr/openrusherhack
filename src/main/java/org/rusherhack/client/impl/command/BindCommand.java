package org.rusherhack.client.impl.command;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.Serializable;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.feature.IFeature;

public final class BindCommand extends Command {
   public BindCommand() {
      super("bind", "Manage keybinds for features");
   }

   @CommandExecutor(subCommand = "clear")
   @CommandExecutor$Argument("key")
   private String clearBinds(Optional<IKey> opt) {
      ObjectIterator it;
      ObjectIterator it2 = it = RusherHackClient.rusherHackClient.getBindManager().getBindRegistry().entrySet().iterator();

      while (it2.hasNext()) {
         Entry entry;
         if (!((entry = (Entry)it.next()).getKey() instanceof IFeature)) {
            it2 = it;
         } else if (opt.isPresent() && !((IKey)entry.getValue()).equals(opt.get())) {
            it2 = it;
         } else {
            RusherHackClient.rusherHackClient.getBindManager().setBind((IBindable)entry.getKey(), NullKey.INSTANCE);
            it2 = it;
         }
      }

      return "Cleared binds";
   }

   @CommandExecutor(subCommand = {"del", "delete", "rm", "remove"})
   @CommandExecutor$Argument("feature")
   private String removeBind(IFeature feature) {
      if (feature instanceof IBindable bindable) {
         RusherHackClient.rusherHackClient.getBindManager().setBind(bindable, NullKey.INSTANCE);
         return "Unbound " + feature.getName();
      } else {
         return String.format("Feature %s is not bindable", new Object[]{feature.getName()});
      }
   }

   @CommandExecutor(subCommand = "list")
   private String listBinds() {
      Object2ObjectMap object2ObjectMap = RusherHackClient.rusherHackClient.getBindManager().getBindRegistry();
      StringJoiner joiner = new StringJoiner(", \n");
      int n = 0;
      ObjectIterator it2 = object2ObjectMap.object2ObjectEntrySet().iterator();

      while (it2.hasNext()) {
         it.unimi.dsi.fastutil.objects.Object2ObjectMap.Entry entry;
         IBindable bindable = (IBindable)(entry = (it.unimi.dsi.fastutil.objects.Object2ObjectMap.Entry)it2.next()).getKey();
         IKey key = (IKey)entry.getValue();
         if (bindable instanceof IFeature && key != null && key != NullKey.INSTANCE) {
            String name = ((IFeature)bindable).getDisplayName();
            n++;
            String str = name + " - " + key.getLabel(true);
            joiner.add(ChatFormatting.GREEN + str + ChatFormatting.RESET);
         }
      }

      Object[] args = new Object[]{n, null};
      args[1] = joiner;
      return String.format("Feature Binds {%s}: \n%s", args);
   }

   @CommandExecutor(subCommand = {"add", "set"})
   @CommandExecutor$Argument({"feature", "key"})
   private String addBind(IFeature feature, IKey key) {
      if (feature instanceof IBindable bindable) {
         RusherHackClient.rusherHackClient.getBindManager().setBind(bindable, key);
         String name = feature.getName();
         return "Bound " + name + " to " + key.getLabel(true);
      } else {
         return String.format("Feature %s is not bindable", new Object[]{feature.getName()});
      }
   }
}
