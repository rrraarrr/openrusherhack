package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.manager.RelationManager;
import java.util.Iterator;
import java.util.Optional;
import java.util.StringJoiner;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.command.arg.PlayerReference;
import org.rusherhack.client.api.utils.objects.PlayerRelation;
import org.rusherhack.client.api.utils.objects.PlayerRelation$State;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class FriendCommand extends Command {
   @CommandExecutor(subCommand = {"del", "delete", "rm", "remove"})
   @CommandExecutor$Argument("name")
   private String removeFriend(PlayerReference playerReference) {
      long l = 35608929795579L;
      RelationManager relationManager = RusherHackClient.rusherHackClient.getRelationManager();
      String str = playerReference.name();
      if (!relationManager.isFriend(str)) {
         return String.format("%s is not a friend", new Object[]{str});
      } else {
         relationManager.removeFriend(str);
         long l2 = 1314968340715028727L ^ l;
         return String.format("Removed %s as a friend", new Object[]{str});
      }
   }

   @CommandExecutor(subCommand = "clear")
   private String clearFriends() {
      RusherHackClient.rusherHackClient.getRelationManager().clearByState(PlayerRelation$State.FRIEND);
      return "Cleared friends";
   }

   @CommandExecutor(subCommand = "add")
   @CommandExecutor$Argument({"name", "alias"})
   private String addFriend(PlayerReference playerReference, Optional<String> opt) {
      long l = 8642039962215L;
      RelationManager relationManager = RusherHackClient.rusherHackClient.getRelationManager();
      String str = playerReference.name();
      if (relationManager.isFriend(str)) {
         return String.format("%s is already a friend", new Object[]{str});
      } else {
         relationManager.addFriendWithAlias(str, opt.orElse(str));
         long l2 = 1024891845712370592L ^ l;
         return String.format("Added %s as a friend", new Object[]{str});
      }
   }

   public FriendCommand() {
      super("friend", "Mark a player as a friend");
   }

   @CommandExecutor(subCommand = "list")
   private String listFriends() {
      RelationManager relationManager = RusherHackClient.rusherHackClient.getRelationManager();
      StringJoiner joiner = new StringJoiner(", ");
      Iterator it = relationManager.getFriends().iterator();

      while (it.hasNext()) {
         PlayerRelation playerRelation = (PlayerRelation)it.next();
         joiner.add(playerRelation.username());
      }

      return "Friends: " + joiner;
   }
}
