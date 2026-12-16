package au.com.addstar.signmaker.commands;

import java.util.EnumSet;
import java.util.List;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import au.com.addstar.signmaker.CharSet;
import au.com.addstar.signmaker.SignMakerPlugin;
import au.com.addstar.signmaker.TextSign;
import au.com.addstar.signmaker.TextWriter;

public class SetFontCommand implements ICommand
{

	@Override
	public String getName()
	{
		return "font";
	}

	@Override
	public String[] getAliases()
	{
		return null;
	}

	@Override
	public String getPermission()
	{
		return "signmaker.set.font";
	}

	@Override
	public String getUsageString( String label, CommandSender sender )
	{
		return label + " <name> <font>";
	}

	@Override
	public String getDescription()
	{
		return "Sets the font on the sign.";
	}

	@Override
	public EnumSet<CommandSenderType> getAllowedSenders()
	{
		return EnumSet.allOf(CommandSenderType.class);
	}

	@Override
	public boolean onCommand( CommandSender sender, String parent, String label, String[] args ) throws BadArgumentException
	{
		if(args.length != 2)
			return false;
		
		SignMakerPlugin plugin = SignMakerPlugin.instance;
		
		TextSign sign = plugin.getSign(args[0]);
		if(sign == null)
			throw new BadArgumentException(0, "That sign does not exist");
		
		CharSet font = TextWriter.getFont(args[1]);
		if(font == null)
			throw new BadArgumentException(1, "Unknown font");
			
		sign.setFont(font.getName());
		
		sign.redraw();
		plugin.saveSign(args[0]);
		if(sender instanceof Player)
			sender.sendMessage(Component.text("Sign Edited", NamedTextColor.GREEN));
		return true;
	}

	@Override
	public List<String> onTabComplete( CommandSender sender, String parent, String label, String[] args )
	{
		if(args.length == 1)
			return SignMakerPlugin.matchString(args[0], SignMakerPlugin.instance.getSignNames());
		else if(args.length == 2)
			return SignMakerPlugin.matchString(args[1], TextWriter.getFonts());
		
		return null;
	}

}
