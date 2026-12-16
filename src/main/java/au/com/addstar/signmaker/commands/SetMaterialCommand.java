package au.com.addstar.signmaker.commands;

import java.util.EnumSet;
import java.util.List;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import au.com.addstar.signmaker.SignMakerPlugin;
import au.com.addstar.signmaker.TextSign;

public class SetMaterialCommand implements ICommand
{

	@Override
	public String getName()
	{
		return "material";
	}

	@Override
	public String[] getAliases()
	{
		return null;
	}

	@Override
	public String getPermission()
	{
		return "signmaker.set.material";
	}

	@Override
	public String getUsageString( String label, CommandSender sender )
	{
		return label + " <name> <material>";
	}

	@Override
	public String getDescription()
	{
		return "Sets the material of the sign.";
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
		Material type;
		type = Material.valueOf(args[1].toUpperCase());
		if(type == null)
			throw new BadArgumentException(1, "Unknown material " + args[3]);
		
		if(!type.isBlock() || type.hasGravity() || !type.isSolid())
			throw new BadArgumentException(1, "Material cannot be an item, a block that falls under gravity, or not a full block");
		
		sign.setMaterial(type);
		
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
		
		return null;
	}

}
