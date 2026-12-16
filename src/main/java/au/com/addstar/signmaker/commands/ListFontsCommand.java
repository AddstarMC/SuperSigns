package au.com.addstar.signmaker.commands;

import java.util.EnumSet;
import java.util.List;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

import au.com.addstar.signmaker.CharSet;
import au.com.addstar.signmaker.TextWriter;

public class ListFontsCommand implements ICommand
{
	@Override
	public String getName()
	{
		return "fonts";
	}

	@Override
	public String[] getAliases()
	{
		return null;
	}

	@Override
	public String getPermission()
	{
		return "signmaker.list.fonts";
	}

	@Override
	public String getUsageString( String label, CommandSender sender )
	{
		return label;
	}

	@Override
	public String getDescription()
	{
		return "Lists all fonts available";
	}

	@Override
	public EnumSet<CommandSenderType> getAllowedSenders()
	{
		return EnumSet.allOf(CommandSenderType.class);
	}

	@Override
	public boolean onCommand( CommandSender sender, String parent, String label, String[] args ) throws BadArgumentException
	{
		if(args.length != 0)
			return false;
		
		List<String> fontNames = TextWriter.getFonts();
		
		sender.sendMessage(Component.text("Fonts available: ", NamedTextColor.GOLD).append(Component.text(fontNames.size(), NamedTextColor.RED)));
		
		for(String fontName : fontNames)
		{
			CharSet font = TextWriter.getFont(fontName);
			sender.sendMessage(Component.text(" " + fontName + " ", NamedTextColor.GRAY).append(Component.text("height: ", NamedTextColor.YELLOW)).append(Component.text(font.getHeight(), NamedTextColor.GRAY)));
		}
		
		return true;
	}

	@Override
	public List<String> onTabComplete( CommandSender sender, String parent, String label, String[] args )
	{
		return null;
	}

}
