package net.serveron.hane;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class ForceChatShare {
    private static Logger logger;
    public static Logger getLogger() { return logger; }
    public static boolean serverStarted = true;

    public static void main(String[] args) throws Exception {
        logger = LoggerFactory.getLogger(ForceChatShare.class);

        Path configFolder = Paths.get(System.getProperty("user.dir")).resolve("fchatshare");
        Config config = new Config(configFolder);

        JDAManager jdaManager = new JDAManager(config);
        FileWatcher fileWatcher = new FileWatcher(Path.of(config.getLogFolder()), jdaManager);
        fileWatcher.run();

        Thread consoleThread = new Thread(() -> {
            Scanner scanner = new Scanner(System.in);
            while(true){
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("stop")) {
                    ForceChatShare.getLogger().warn("Stopping the program...");
                    fileWatcher.shutdown();
                    jdaManager.shutdown();
                    System.exit(0);
                }
            }
        });
        consoleThread.start();

        try {
            consoleThread.join();
        } catch (InterruptedException e) {
            e.fillInStackTrace();
        }
    }
}