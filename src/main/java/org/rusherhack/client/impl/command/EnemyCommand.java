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

public final class EnemyCommand extends Command {
   @CommandExecutor(subCommand = "list")
   private String listEnemies() {
      RelationManager relationManager = RusherHackClient.rusherHackClient.getRelationManager();
      StringJoiner joiner = new StringJoiner(", ");
      Iterator it = relationManager.getEnemies().iterator();

      while (it.hasNext()) {
         PlayerRelation playerRelation = (PlayerRelation)it.next();
         joiner.add(playerRelation.username());
      }

      return "Enemies: " + joiner;
   }

   public EnemyCommand() {
      super("enemy", "Mark a player as an enemy");
   }

   @CommandExecutor(subCommand = "add")
   @CommandExecutor$Argument({"name", "alias"})
   private String addEnemy(PlayerReference playerReference, Optional<String> opt) {
      long l = 24744579089643L;
      RelationManager relationManager = RusherHackClient.rusherHackClient.getRelationManager();
      String str = playerReference.name();
      if (relationManager.isEnemy(str)) {
         return String.format("%s is already an enemy", new Object[]{str});
      } else {
         relationManager.addEnemyWithAlias(str, opt.orElse(str));
         long l2 = 258532320655508681L ^ l;
         return String.format("Added %s as an enemy", new Object[]{str});
      }
   }

   @CommandExecutor(subCommand = {"del", "delete", "rm", "remove"})
   @CommandExecutor$Argument("name")
   private String removeEnemy(PlayerReference playerReference) {
      long l = 53018476826011L;
      RelationManager relationManager = RusherHackClient.rusherHackClient.getRelationManager();
      String str = playerReference.name();
      if (!relationManager.isEnemy(str)) {
         return String.format("%s is not an enemy", new Object[]{str});
      } else {
         relationManager.removeEnemy(str);
         long l2 = 1744160351924170625L ^ l;
         return String.format("Removed %s as an enemy", new Object[]{str});
      }
   }

   @CommandExecutor(subCommand = "clear")
   private String clearEnemies() {
      RusherHackClient.rusherHackClient.getRelationManager().clearByState(PlayerRelation$State.ENEMY);
      return "Cleared enemies";
   }
}
