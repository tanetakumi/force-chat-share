package net.serveron.hane;

import com.moandjiezana.toml.Toml;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private final File config;
    private String token;
    private String channelId;
    private String screen;
    private String logFolder;
    public Config(Path dataFolder) throws Exception {
        config = new File(dataFolder.resolve("fchatshare.toml").toUri());
        load();
    }

    public void load() throws Exception {
        if(!config.exists()){
            boolean _0 = config.getParentFile().mkdirs();
            InputStream input = ForceChatShare.class.getResourceAsStream("/" + config.getName());
            if(input==null){
                throw new Exception("Config data is null");
            }
            Files.copy(input, config.toPath());
            ForceChatShare.getLogger().info("Configファイルを生成しました。プログラムを終了します。");
            System.exit(0);
        }

        Toml toml = new Toml().read(config);
        token = toml.getString("token");
        channelId = toml.getString("channelId");
        screen = toml.getString("screen");
        logFolder = toml.getString("logfolder");
    }


    public String getToken() { return token; }
    public String getChannelId() { return channelId; }
    public String getScreen() { return screen; }
    public String getLogFolder() { return logFolder; }
}
