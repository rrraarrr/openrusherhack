package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.command.arg.BlockArg;
import org.rusherhack.client.impl.command.arg.BlockReferenceArg;
import org.rusherhack.client.impl.command.arg.EnchantReferenceArg;
import org.rusherhack.client.impl.command.arg.EntityTypeArg;
import org.rusherhack.client.impl.command.arg.FeatureArg;
import org.rusherhack.client.impl.command.arg.FontArg;
import org.rusherhack.client.impl.command.arg.ItemArg;
import org.rusherhack.client.impl.command.arg.ItemReferenceArg;
import org.rusherhack.client.impl.command.arg.KeyArg;
import org.rusherhack.client.impl.command.arg.MacroArg;
import org.rusherhack.client.impl.command.arg.ModuleArg;
import org.rusherhack.client.impl.command.arg.PlayerReferenceArg;
import org.rusherhack.client.impl.command.arg.SettingArg;
import org.rusherhack.client.impl.command.arg.SettingValueArg;
import org.rusherhack.client.impl.command.arg.WaypointArg;
import org.rusherhack.client.impl.gui.console.CommandSuggestionPopup;
import org.rusherhack.client.impl.gui.console.ConsoleWindow;
import org.rusherhack.client.impl.command.BaritoneCommand;
import org.rusherhack.client.impl.command.BindCommand;
import org.rusherhack.client.impl.command.BreedCommand;
import org.rusherhack.client.impl.command.ClearCommand;
import org.rusherhack.client.impl.command.ConnectCommand;
import org.rusherhack.client.impl.command.CoordsCommand;
import org.rusherhack.client.impl.command.CreditsCommand;
import org.rusherhack.client.impl.command.DeathcoordsCommand;
import org.rusherhack.client.impl.command.DebugdumpCommand;
import org.rusherhack.client.impl.command.DisconnectCommand;
import org.rusherhack.client.impl.command.DrawnCommand;
import org.rusherhack.client.impl.command.EnemyCommand;
import org.rusherhack.client.impl.command.FakeplayerCommand;
import org.rusherhack.client.impl.command.FindstrongholdCommand;
import org.rusherhack.client.impl.command.FriendCommand;
import org.rusherhack.client.impl.command.HclipCommand;
import org.rusherhack.client.impl.command.HelpCommand;
import org.rusherhack.client.impl.command.MacroCommand;
import org.rusherhack.client.impl.command.ModulesCommand;
import org.rusherhack.client.impl.command.NamemcCommand;
import org.rusherhack.client.impl.command.NotifyCommand;
import org.rusherhack.client.impl.command.OpenfolderCommand;
import org.rusherhack.client.impl.command.PanicCommand;
import org.rusherhack.client.impl.command.PeekCommand;
import org.rusherhack.client.impl.command.PitchCommand;
import org.rusherhack.client.impl.command.PluginCommand;
import org.rusherhack.client.impl.command.PrefixCommand;
import org.rusherhack.client.impl.command.ReloadCommand;
import org.rusherhack.client.impl.command.ResetCommand;
import org.rusherhack.client.impl.command.SendCommand;
import org.rusherhack.client.impl.command.ShutdownCommand;
import org.rusherhack.client.impl.command.TestCommand;
import org.rusherhack.client.impl.command.ToggleCommand;
import org.rusherhack.client.impl.command.TravelCommand;
import org.rusherhack.client.impl.command.VclipCommand;
import org.rusherhack.client.impl.command.YawCommand;

import java.awt.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.config.TextConfiguration;
import org.rusherhack.client.api.events.internal.EventCommand;
import org.rusherhack.client.api.feature.command.arg.BlockReference;
import org.rusherhack.client.api.feature.command.arg.EnchantReference;
import org.rusherhack.client.api.feature.command.arg.ItemReference;
import org.rusherhack.client.api.feature.command.arg.PlayerReference;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.CommandManager;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.serialize.TextSerializable;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.Setting$ValueHolder;

public final class ClientCommandManager extends CommandManager implements TextSerializable {
   public String prefix;
   private final CommandSuggestionPopup commandSuggestionPopup;
   private final TextConfiguration textConfiguration;
   private static final ClientCommandSource clientCommandSource = new ClientCommandSource();

   @Subscribe(priority = -9999)
   private void onCommand(EventCommand event) {
      event.setOutput((Component)super.dispatcher.execute(clientCommandSource, event.getInput()));
   }

   public String serializePrefix() {
      return this.getPrefix();
   }

   @Override
   public void registerFeature(AbstractCommand cmd) {
      super.registerFeature(cmd);
      RusherHackClient.rusherHackClient.getRusherHackRegistry().register(cmd);
   }

   public void setPrefixAndSave(String str) {
      this.deserializePrefix(str);
      RusherHackClient.rusherHackClient.getConfigManager().saveConfig(this.textConfiguration);
   }

   public boolean deserializePrefix(String str) {
      this.prefix = str;
      this.prefix = this.getPrefix();
      return true;
   }

   @Override
   public boolean shouldSerialize(boolean flag) {
      if (!flag) {
         return true;
      } else {
         return false;
      }
   }

   private void registerArgumentParsers() {
      super.commandProcessor.addArgumentParser(IFeature.class, new FeatureArg());
      super.commandProcessor.addArgumentParser(Font.class, new FontArg());
      super.commandProcessor.addArgumentParser(IKey.class, new KeyArg());
      super.commandProcessor.addArgumentParser(Setting.class, new SettingArg());
      super.commandProcessor.addArgumentParser(Setting$ValueHolder.class, new SettingValueArg());
      super.commandProcessor.addArgumentParser(PlayerReference.class, new PlayerReferenceArg());
      super.commandProcessor.addArgumentParser(EntityType.class, new EntityTypeArg());
      super.commandProcessor.addArgumentParser(Block.class, new BlockArg());
      super.commandProcessor.addArgumentParser(BlockReference.class, new BlockReferenceArg());
      super.commandProcessor.addArgumentParser(Item.class, new ItemArg());
      super.commandProcessor.addArgumentParser(ItemReference.class, new ItemReferenceArg());
      super.commandProcessor.addArgumentParser(EnchantReference.class, new EnchantReferenceArg());
      super.commandProcessor.addArgumentParser(Macro.class, new MacroArg());
      super.commandProcessor.addArgumentParser(Waypoint.class, new WaypointArg());
      super.commandProcessor.addArgumentParser(IModule.class, new ModuleArg());
      super.commandProcessor.addArgumentParser(Module.class, new ModuleArg());
   }

   public EventCommand executeCommand(String str, boolean flag) {
      if (str.startsWith(this.getPrefix())) {
         str = str.substring(this.getPrefix().length());
      }

      EventCommand event = new EventCommand(str);
      RusherHackClient.eventBus.post(event);
      RusherHackClient.eventBus.post(event, Stage.POST);
      if (flag && event.getOutputAsComponent() != null) {
         ConsoleWindow.INSTANCE.echoingCommand = true;
         ChatUtils.print(event.getOutputAsComponent());
         ConsoleWindow.INSTANCE.echoingCommand = false;
      }

      return event;
   }

   public ClientCommandManager() {
      super(RusherHackAPI.createLogger("Commands"));

      this.textConfiguration = TextConfiguration.createConfiguration("command_prefix");
      super.dispatcher = new ClientCommandDispatcher(this);
      this.prefix = "*";
      this.registerArgumentParsers();
      this.registerBuiltinCommands();
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.textConfiguration, this);
      this.commandSuggestionPopup = new CommandSuggestionPopup(this);
      RusherHackClient.eventBus.subscribe(this);
   }

   public CommandSuggestionPopup getCommandSuggestionPopup() {
      return this.commandSuggestionPopup;
   }

   private void registerBuiltinCommands() {
      if (RusherHackClient.IS_DEV_ENV) {
         this.registerFeature(new DebugdumpCommand());
         this.registerFeature(new TestCommand());
      }

      this.registerFeature(new ClearCommand());
      this.registerFeature(new SendCommand());
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerFeature(new BaritoneCommand());
      }

      this.registerFeature(new BindCommand());
      this.registerFeature(new CreditsCommand());
      this.registerFeature(new DrawnCommand());
      this.registerFeature(new EnemyCommand());
      this.registerFeature(new FakeplayerCommand());
      this.registerFeature(new FriendCommand());
      this.registerFeature(new HelpCommand());
      this.registerFeature(new MacroCommand());
      this.registerFeature(new ModulesCommand());
      this.registerFeature(new NotifyCommand());
      this.registerFeature(new OpenfolderCommand());
      this.registerFeature(new PanicCommand());
      this.registerFeature(new PluginCommand());
      this.registerFeature(new PrefixCommand());
      this.registerFeature(new ReloadCommand());
      this.registerFeature(new ResetCommand());
      this.registerFeature(new ShutdownCommand());
      this.registerFeature(new ToggleCommand());
      this.registerFeature(new BreedCommand());
      this.registerFeature(new CoordsCommand());
      this.registerFeature(new DeathcoordsCommand());
      this.registerFeature(new FindstrongholdCommand());
      this.registerFeature(new HclipCommand());
      this.registerFeature(new PeekCommand());
      this.registerFeature(new PitchCommand());
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerFeature(new TravelCommand());
      }

      this.registerFeature(new VclipCommand());
      this.registerFeature(new YawCommand());
      this.registerFeature(new ConnectCommand());
      this.registerFeature(new DisconnectCommand());
      this.registerFeature(new NamemcCommand());
   }

   @Override
   public String getPrefix() {
      return this.prefix.isBlank() ? "*" : this.prefix;
   }
   public boolean deserialize(java.lang.String _a0) { return this.deserializePrefix(_a0); }
   public java.lang.String serialize() { return this.serializePrefix(); }
}
