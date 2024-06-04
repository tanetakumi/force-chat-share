package net.serveron.hane.utils;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.ISnowflake;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.selections.SelectMenu;
import net.dv8tion.jda.api.interactions.components.selections.StringSelectMenu;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public class JDAUtil {
    public static void deleteAllGuildCommands(JDA jda){
        jda.getGuilds().forEach(guild -> {
            guild.retrieveCommands().queue(commands -> {
                commands.forEach(cmd -> {
                    guild.deleteCommandById(cmd.getId()).queue();
                });
            });
        });
    }

    public static void deleteAllGlobalCommands(JDA jda){
        jda.retrieveCommands().queue(commands -> {
            commands.forEach(cmd -> {
                jda.deleteCommandById(cmd.getId()).queue();
            });
        });
    }

    public static List<String> getRoleList(@Nullable  Member member){
        if(member == null) {
            return Collections.emptyList();
        } else {
            return member.getRoles().stream().map(ISnowflake::getId).toList();
        }
    }

    public static SelectMenu getSelectMenu(@Nullable Message message, String id) {
        if (message != null) {
            List<ActionRow> actionRows = message.getActionRows();
            for (ActionRow actionRow : actionRows) {
                if (actionRow.getActionComponents().get(0) instanceof SelectMenu selectMenu) {
                    if(selectMenu.getId()!=null && selectMenu.getId().equals(id)) {
                        return selectMenu;
                    }
                }
            }
        }
        return null;
    }

    public static SelectMenu createSelectMenu(String id, List<String> serverList){
        StringSelectMenu.Builder selectMenuBuilder = StringSelectMenu.create(id);
        serverList.forEach(srv -> selectMenuBuilder.addOption(srv, srv));
        return selectMenuBuilder.build();
    }
}
