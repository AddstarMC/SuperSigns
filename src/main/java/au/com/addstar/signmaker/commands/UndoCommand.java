package au.com.addstar.signmaker.commands;

import java.util.EnumSet;
import java.util.List;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

import au.com.addstar.signmaker.SignMakerPlugin;
import au.com.addstar.signmaker.TextSign;

public class UndoCommand implements ICommand
{
	@Override
	public String getName()
	{
		return "undo";
	}

	@Override
	public String[] getAliases()
	{
		return null;
	}

	@Override
	public String getPermission()
	{
		return "signmaker.undo";
	}

	@Override
	public String getUsageString( String label, CommandSender sender )
	{
		return label;
	}

	@Override
	public String getDescription()
	{
		return "Undoes the last write or sign";
	}

	@Override
	public EnumSet<CommandSenderType> getAllowedSenders()
	{
		return EnumSet.of(CommandSenderType.Player);
	}

	@Override
	public boolean onCommand( CommandSender sender, String parent, String label, String[] args ) throws BadArgumentException
	{
		if(args.length != 0)
			return false;
		
		TextSign sign = SignMakerPlugin.lastSign.remove(sender);
		String name = SignMakerPlugin.lastSignName.remove(sender);
		
		if(sign == null)
			throw new IllegalArgumentException("You have nothing to undo");
		
		sign.clear();
		
		if(name != null)
		{
			SignMakerPlugin.instance.removeSign(name);
			SignMakerPlugin.instance.saveSign(name);
		}
		
		sender.sendMessage(Component.text("Last sign undone", NamedTextColor.GREEN));
		
		return true;
	}

	@Override
	public List<String> onTabComplete( CommandSender sender, String parent, String label, String[] args )
	{
		return null;
	}

}
