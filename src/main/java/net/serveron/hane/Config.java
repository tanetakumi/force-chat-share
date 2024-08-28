package net.serveron.hane;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import org.slf4j.Logger;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.concurrent.CompletableFuture;

public class Config {
    private final File configFile;
    private Configuration config;
    private final Logger logger = ForceChatShare.getLogger();

    public Config(File dataFolder) throws Exception {
        this.configFile = new File(dataFolder, "config.json");
        try {
            load();
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    public void load() throws Exception {
        if(!configFile.exists()){
            boolean _0 = configFile.getParentFile().mkdirs();
            InputStream input = ForceChatShare.class.getResourceAsStream("/" + configFile.getName());
            if(input==null){
                throw new Exception("Config data is null");
            }
            Files.copy(input, configFile.toPath());
            logger.info("Configファイルを生成しました。プログラムを終了します。");
            System.exit(0);
        }

        try (JsonReader reader = new JsonReader(new FileReader(configFile))) {
            Gson gson = new Gson();
            this.config = gson.fromJson(reader, Configuration.class);
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    public void write() {
        CompletableFuture.runAsync(() -> {
            Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
            String jsonString = gson.toJson(config);

            try (FileWriter fileWriter = new FileWriter(configFile)) {
                fileWriter.write(jsonString);
                logger.info("update config");
            } catch (Exception e) {
                logger.error(e.getMessage());
            }
        });
    }

    public String getToken() { return config.token; }
    public String getChannel() { return config.channel; }
    public String getScreen() { return config.screen; }
    public String getLogFolder() { return config.logFolder; }

    static class Configuration {
        String token;
        String channel;
        String screen;
        String logFolder;

        public Configuration(String token, String channel, String screen, String logFolder) {
            this.token = token;
            this.channel = channel;
            this.screen = screen;
            this.logFolder = logFolder;
        }
    }
}
