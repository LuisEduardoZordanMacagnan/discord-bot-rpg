package org.example.discord;

import io.github.cdimascio.dotenv.Dotenv;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.sharding.DefaultShardManagerBuilder;
import net.dv8tion.jda.api.sharding.ShardManager;
import org.example.commands.CommandManager;
import org.example.controle.Outros;

import javax.security.auth.login.LoginException;

public class Bot extends ListenerAdapter {

    private final Dotenv config;
    private final ShardManager shardManager;

    public Bot() throws LoginException {
        config = Dotenv.configure().load();

        DefaultShardManagerBuilder builder = DefaultShardManagerBuilder.createDefault(config.get("DISCORD_TOKEN"));
        builder.setStatus(OnlineStatus.ONLINE);
        builder.setActivity(Activity.listening("aos seus comandos"));
        builder.addEventListeners(new CommandManager());
        shardManager = builder.build();

        // Listeners

    }

    public ShardManager getShardManager() {
        return shardManager;
    }

    public Dotenv getConfig(){
        return config;
    }

    public static void main(String[] arguments) throws Exception
    {
        try {
            Bot bot = new Bot();
        } catch (LoginException e){
            System.out.println("ERRO: Token invalido");
        }
    }
}
