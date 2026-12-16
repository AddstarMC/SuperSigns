package au.com.addstar.signmaker.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

import static net.kyori.adventure.text.Component.text;


/**
 * This allows sub commands to be handled in a clean easily expandable way.
 * Just create a new command that implements ICommand
 * Then register it with registerCommand() in the static constructor
 * 
 * @author Schmoller
 *
 */
public class CommandDispatcher
{
	public static Pattern usageArgumentPattern = Pattern.compile("(\\[<.*?>\\])|(\\[.*?\\])|(<.*?>)");
	
	private String mRootCommandDescription;
	private HashMap<String, ICommand> mCommands;
	
	private ICommand mDefaultCommand = null;
	
	public CommandDispatcher(String description)
	{
		mCommands = new HashMap<String, ICommand>();
		
		mRootCommandDescription = description;
		
		registerCommand(new InternalHelp());
	}
	/**
	 * Registers a command to be handled by this dispatcher
	 * @param command the command to register
	 */
	public void registerCommand(ICommand command)
	{
		mCommands.put(command.getName().toLowerCase(), command);
	}
	
	public void setDefault(ICommand command)
	{
		mDefaultCommand = command;
	}
	
	public boolean dispatchCommand(CommandSender sender, String parent, String label, String[] args)
	{
		parent += label + " ";
		
		if(args.length == 0 && mDefaultCommand == null)
		{
			displayUsage(sender, parent, label, null);
			return true;
		}
		
		ICommand com = null;
		String subCommand = "";
		
		String[] subArgs = args;
		
		if(args.length > 0)
		{
			subCommand = args[0].toLowerCase();
			subArgs = (args.length > 1 ? Arrays.copyOfRange(args, 1, args.length) : new String[0]);
			
			if(mCommands.containsKey(subCommand))
				com = mCommands.get(subCommand);
			else
			{
				// Check aliases
	AliasCheck:	for(Entry<String, ICommand> ent : mCommands.entrySet())
				{
					if(ent.getValue().getAliases() != null)
					{
						String[] aliases = ent.getValue().getAliases();
						for(String alias : aliases)
						{
							if(subCommand.equalsIgnoreCase(alias))
							{
								com = ent.getValue();
								break AliasCheck;
							}
						}
					}
				}
			}
		}
		
		if(com == null)
			com = mDefaultCommand;
		
		// Was not found
		if(com == null)
		{
			displayUsage(sender, parent, label, subCommand);
			return true;
		}
		
		// Check that the sender is correct
		if(!com.getAllowedSenders().contains(CommandSenderType.from(sender)))
		{
			if(com == mDefaultCommand)
				displayUsage(sender, parent, label, subCommand);
			else
				sender.sendMessage(text(String.format("%s %s cannot be called from the %s", label, subCommand, CommandSenderType.from(sender)), NamedTextColor.RED));
			return true;
		}
		
		// Check that they have permission
		if(com.getPermission() != null && !sender.hasPermission(com.getPermission()))
		{
			sender.sendMessage(text(String.format("You do not have permission to use %s %s", label, subCommand), NamedTextColor.RED));
			return true;
		}
		
		try
		{
			if(!com.onCommand(sender, parent, subCommand, subArgs))
				sender.sendMessage(text("Usage: " + parent + com.getUsageString(subCommand, sender), NamedTextColor.RED));
		}
		catch(BadArgumentException e)
		{
			TextComponent.Builder cmdString = Component.text().color(NamedTextColor.GRAY).append(text(parent));
			for(int i = 0; i < args.length; ++i)
			{
				if(i == e.getArgument() + 1)
					cmdString.append(text(args[i], NamedTextColor.RED));
				else
					cmdString.append(text(args[i]));
				
				cmdString.append(text(" "));
			}
			
			if(e.getArgument() >= args.length - 1)
				cmdString.append(text("?", NamedTextColor.RED));
			
			sender.sendMessage(text("Error in command: ", NamedTextColor.RED).append(cmdString.build()));
			sender.sendMessage(text(" " + e.getMessage(), NamedTextColor.RED));
			
			for(String line : e.getInfoLines())
				sender.sendMessage(text(" " + line, NamedTextColor.GRAY));
		}
		catch(IllegalArgumentException e)
		{
			sender.sendMessage(text(String.valueOf(e.getMessage()), NamedTextColor.RED));
		}
		catch(IllegalStateException e)
		{
			sender.sendMessage(text(String.valueOf(e.getMessage()), NamedTextColor.RED));
		}
		
		return true;
	}
	private void displayUsage(CommandSender sender, String parent, String label, String subcommand)
	{
		TextComponent.Builder usage = Component.text();
		
		boolean first = true;
		boolean odd = true;
		// Build the list
		for(ICommand command : mCommands.values())
		{
			// Check that the sender is correct
			if(!command.getAllowedSenders().contains(CommandSenderType.from(sender)))
				continue;
			
			// Check that they have permission
			if(command.getPermission() != null && !sender.hasPermission(command.getPermission()))
				continue;
			
			NamedTextColor color = odd ? NamedTextColor.WHITE : NamedTextColor.GRAY;
			odd = !odd;
			
			if(first)
				usage.append(text(command.getName(), color));
			else
				usage.append(text(", " + command.getName(), color));
			
			first = false;
		}
		
		if(subcommand != null)
			sender.sendMessage(text("Unknown command: ", NamedTextColor.RED).append(text(parent, NamedTextColor.WHITE)).append(text(subcommand, NamedTextColor.GOLD)));
		else
			sender.sendMessage(text("No command specified: ", NamedTextColor.RED).append(text(parent, NamedTextColor.WHITE)).append(text("<command>", NamedTextColor.GOLD)));

		if(!first)
		{
			sender.sendMessage(text("Valid commands are:"));
			sender.sendMessage(usage.build());
		}
		else
			sender.sendMessage(text("There are no commands available to you"));
		
		
	}
	
	public List<String> tabComplete( CommandSender sender, String parent, String label, String[] args )
	{
		parent += label + " ";
		
		List<String> results = new ArrayList<String>();
		if(args.length == 1) // Tab completing the sub command
		{
			for(ICommand registeredCommand : mCommands.values())
			{
				if(registeredCommand.getName().toLowerCase().startsWith(args[0].toLowerCase()))
				{
					// Check that the sender is correct
					if(!registeredCommand.getAllowedSenders().contains(CommandSenderType.from(sender)))
						continue;
					
					// Check that they have permission
					if(registeredCommand.getPermission() != null && !sender.hasPermission(registeredCommand.getPermission()))
						continue;
					
					results.add(registeredCommand.getName());
				}
			}
		}
		else
		{
			// Find the command to use
			String subCommand = args[0].toLowerCase();
			String[] subArgs = (args.length > 1 ? Arrays.copyOfRange(args, 1, args.length) : new String[0]);
			
			ICommand com = null;
			if(mCommands.containsKey(subCommand))
			{
				com = mCommands.get(subCommand);
			}
			else
			{
				// Check aliases
	AliasCheck:	for(Entry<String, ICommand> ent : mCommands.entrySet())
				{
					if(ent.getValue().getAliases() != null)
					{
						String[] aliases = ent.getValue().getAliases();
						for(String alias : aliases)
						{
							if(subCommand.equalsIgnoreCase(alias))
							{
								com = ent.getValue();
								break AliasCheck;
							}
						}
					}
				}
			}
			
			// Was not found
			if(com == null)
			{
				return results;
			}
			
			// Check that the sender is correct
			if(!com.getAllowedSenders().contains(CommandSenderType.from(sender)))
				return results;
			
			// Check that they have permission
			if(com.getPermission() != null && !sender.hasPermission(com.getPermission()))
				return results;
			
			results = com.onTabComplete(sender, parent, subCommand, subArgs);
			if(results == null)
				return new ArrayList<String>();
		}
		return results;
	}
	
	/**
	 * Colours a usage string: optional arguments green, required arguments gold, the rest yellow.
	 */
	public static Component colorUsage(String usage)
	{
		Matcher matcher = usageArgumentPattern.matcher(usage);
		TextComponent.Builder builder = Component.text().color(NamedTextColor.YELLOW);
		int last = 0;
		
		while(matcher.find())
		{
			if(matcher.start() > last)
				builder.append(text(usage.substring(last, matcher.start())));
			
			if(matcher.group(1) != null)
				builder.append(text(matcher.group(1), NamedTextColor.GREEN));
			else if(matcher.group(2) != null)
				builder.append(text(matcher.group(2), NamedTextColor.GREEN));
			else
				builder.append(text(matcher.group(3), NamedTextColor.GOLD));
			
			last = matcher.end();
		}
		
		if(last < usage.length())
			builder.append(text(usage.substring(last)));
		
		return builder.build();
	}
	
	private class InternalHelp implements ICommand
	{
		@Override
		public String getName()
		{
			return "help";
		}

		@Override
		public String[] getAliases()
		{
			return null;
		}

		@Override
		public String getPermission()
		{
			return null;
		}

		@Override
		public String getUsageString( String label, CommandSender sender )
		{
			return label;
		}

		@Override
		public String getDescription()
		{
			return "Displays this screen.";
		}

		@Override
		public EnumSet<CommandSenderType> getAllowedSenders()
		{
			return EnumSet.allOf(CommandSenderType.class);
		}
		
		@Override
		public boolean onCommand( CommandSender sender, String parent, String label, String[] args )
		{
			if(args.length != 0)
				return false;
			
			sender.sendMessage(Component.empty());
			sender.sendMessage(text(parent, NamedTextColor.YELLOW).append(text("<command>", NamedTextColor.GOLD)));
			sender.sendMessage(text("\u25B7 " + mRootCommandDescription, NamedTextColor.GRAY));
			sender.sendMessage(text("Available commands:", NamedTextColor.YELLOW));
			
			if(mDefaultCommand != null)
			{
				if(mDefaultCommand.getAllowedSenders().contains(CommandSenderType.from(sender)) && (mDefaultCommand.getPermission() == null || sender.hasPermission(mDefaultCommand.getPermission())))
				{
					sender.sendMessage(text(parent, NamedTextColor.WHITE).append(colorUsage(mDefaultCommand.getUsageString(mDefaultCommand.getName(), sender))));
					
					String[] descriptionLines = mDefaultCommand.getDescription().split("\n");
					for(String line : descriptionLines)
						sender.sendMessage(text(" \u25B7 " + line, NamedTextColor.GRAY));
				}
			}
			
			for(ICommand command : mCommands.values())
			{
				// Dont show commands that are irrelevant
				if(!command.getAllowedSenders().contains(CommandSenderType.from(sender)))
					continue;
				
				if(command.getPermission() != null && !sender.hasPermission(command.getPermission()))
					continue;
				
				
				sender.sendMessage(text(" ").append(text(parent, NamedTextColor.WHITE)).append(colorUsage(command.getUsageString(command.getName(), sender))));
				
				String[] descriptionLines = command.getDescription().split("\n");
				for(String line : descriptionLines)
					sender.sendMessage(text(" \u25B7 " + line, NamedTextColor.GRAY));
			}
			return true;
		}

		@Override
		public List<String> onTabComplete( CommandSender sender, String parent, String label, String[] args )
		{
			return null;
		}
		
	}
}
