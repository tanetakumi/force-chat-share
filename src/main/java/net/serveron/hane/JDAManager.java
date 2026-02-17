package net.serveron.hane;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.serveron.hane.utils.Executor;


public class JDAManager extends ListenerAdapter{

    private JDA jda;
    private final Config config;

    public JDAManager(Config config) throws InterruptedException{
        this.config = config;
        initDiscordBot();
    }
    private void initDiscordBot() throws InterruptedException {
        String token = config.getToken();
        if(token.isEmpty()){
            ForceChatShare.getLogger().info("Discord bot is disabled due to the empty token");
        } else {
            ForceChatShare.getLogger().info("Initialize JDA");
            if(jda==null){
                jda = JDABuilder.createLight(config.getToken())
                        .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                        .addEventListeners(this)
                        .build().awaitReady();
            } else {
                ForceChatShare.getLogger().warn("JDAは起動しています。");
            }
        }
    }

    public void shutdown(){
        if (jda != null) {
            jda.getEventManager().getRegisteredListeners().forEach(listener -> jda.getEventManager().unregister(listener));
            jda.shutdown();
        }
    }

    @SuppressWarnings("ConstantConditions")
    public void sendMessage(String message){
        jda.getTextChannelById(config.getChannel()).sendMessage(message).queue();
    }

    @SuppressWarnings("ConstantConditions")
    public void sendJoinMessage(String playerName){
        EmbedBuilder eb = new EmbedBuilder();
        eb.setAuthor(playerName+" が参加しました", null,"https://cravatar.eu/avatar/"+playerName);
        eb.setColor(0x00ff00);
        jda.getTextChannelById(config.getChannel()).sendMessageEmbeds(eb.build()).queue();
    }

    @SuppressWarnings("ConstantConditions")
    public void sendLeaveMessage(String playerName){
        EmbedBuilder eb = new EmbedBuilder();
        eb.setAuthor(playerName+" が退出しました", null,"https://cravatar.eu/avatar/"+playerName);
        eb.setColor(0x999999);
        jda.getTextChannelById(config.getChannel()).sendMessageEmbeds(eb.build()).queue();
    }

    @SuppressWarnings("ConstantConditions")
    public void startMessage(){
        EmbedBuilder eb = new EmbedBuilder();
        eb.setAuthor("\uD83D\uDC25サーバーが起動しました。");
        eb.setColor(0x00ff00);
        jda.getTextChannelById(config.getChannel()).sendMessageEmbeds(eb.build()).queue();
    }

    @SuppressWarnings("ConstantConditions")
    public void stopMessage(){
        EmbedBuilder eb = new EmbedBuilder();
        eb.setAuthor("\uD83D\uDC25サーバーが終了しました。");
        eb.setColor(0x999999);
        jda.getTextChannelById(config.getChannel()).sendMessageEmbeds(eb.build()).queue();
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent e){
        if(e.getAuthor().isBot()){
            return;
        }

        String id = e.getChannel().getId();
        if(id.equals(config.getChannel())){
            if(!e.getAuthor().isBot()){
                String username = (e.getMember() != null && e.getMember().getNickname()!=null) ? e.getMember().getNickname() : e.getAuthor().getName();
                String[] formattedMessage = formatMessage(e.getMessage());
                for (int i = 0; i < formattedMessage.length; i++) {
                    String mes = "<"+username+"> "+formattedMessage[i];
                    if(!config.getScreen().isEmpty() && ForceChatShare.serverStarted){
                        Executor.asyncExecuteScript(new String[]{"screen","-S", config.getScreen(), "-X", "stuff", "say "+mes+"\015"}, (str)->{});
                    }
                }
            }
        }
    }

    private String[] formatMessage(Message message){
        String rawText = message.getContentDisplay();
        if (rawText.length() > 128) {
            rawText = rawText.substring(0, 127) + "(以下略)";
        }
        String[] text = rawText.split("\n");
        for (int i = 0; i < text.length; i++) {
            text[i] = text[i].replace("(https?://\\S+)(\\s|$)", "(URL)");

            if(!message.getAttachments().isEmpty()) {
                text[i] = "(添付ファイル) " + text[i];
            }
            if(message.getReferencedMessage() != null) {
                text[i] = ">> " + text[i];
            }
        }
        return text;
    }
}
