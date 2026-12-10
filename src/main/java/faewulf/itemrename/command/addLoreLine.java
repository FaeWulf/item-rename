package faewulf.itemrename.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import faewulf.itemrename.util.loreEditor;
import faewulf.itemrename.util.ownerCheck;
import faewulf.itemrename.util.permission;
import faewulf.itemrename.util.stringParser;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class addLoreLine {

    static public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("addloreline")
                        .requires(permission.require(permission.ADDLORELINE))
                        .then(Commands.argument("lore", StringArgument.greedyString())
                                .executes(addLoreLine::run)
                        )
        );
    }

    static private int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {

        ServerPlayer player = context.getSource().getPlayerOrException();

        //get holding item
        ItemStack holding = player.getItemInHand(InteractionHand.MAIN_HAND);

        //if not holding anything
        if (holding.isEmpty()) {
            throw new SimpleCommandExceptionType(
                    Component.nullToEmpty("You must hold an item to modify it.")).create();
        }

        ownerCheck.check(player, holding);

        List<Component> formatted = new ArrayList<>();
        try {
            //get input string
            String name = StringArgument.getString(context, "lore");

            // Break down the string using \n
            String[] list = name.split("\\\\n");

            //parse string to text format
            for (String s : list) {
                formatted.add(stringParser.stringToText(s));
            }


        } catch (IllegalArgumentException exception) {
            throw new SimpleCommandExceptionType(Component.nullToEmpty(exception.getMessage())).create();
        }

//        if (Objects.requireNonNull(Formatting.strip(formatted.getString())).isEmpty()) {
//            throw new SimpleCommandExceptionType(
//                    Text.of("Invalid string.")).create();
//        }

        //holding.set(DataComponentTypes.LORE, formatted);

        for (Component text : formatted) {
            loreEditor.addLore(holding, text);
        }

        return 0;
    }

}
