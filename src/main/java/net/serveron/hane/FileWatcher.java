package net.serveron.hane;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileWatcher {

    private final Path filePath;
    private WatchService watchService;
    private final ExecutorService executorService;
    private Consumer<String> sendChat;


    public FileWatcher(Path path){
        filePath = path;
        executorService = Executors.newSingleThreadExecutor();
    }

    public void register(Consumer<String> sendChat){
        this.sendChat = sendChat;
    }

    public void shutdown()  {
        try {
            watchService.take();
            watchService.close();
            executorService.shutdown();
        } catch (IOException | InterruptedException e) {
            ForceChatShare.getLogger().error(e.getMessage());
        }
    }

    public void run(){
        executorService.execute(() -> {
            try{
                List<String> previousContent = readFile(filePath);
                watchService = FileSystems.getDefault().newWatchService();
                filePath.getParent().register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);

                while (true) {
                    WatchKey key = watchService.take();
                    for (WatchEvent<?> event : key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();

                        if (kind == StandardWatchEventKinds.ENTRY_MODIFY) {
                            Path changed = (Path) event.context();
                            if (changed.endsWith(filePath.getFileName())) {
                                List<String> currentContent = readFile(filePath);
                                onDiff(previousContent, currentContent);
                                previousContent = currentContent;
                            }
                        }
                    }
                    boolean valid = key.reset();
                    if (!valid) {
                        break;
                    }
                }
            } catch (Exception e){
                ForceChatShare.getLogger().info(e.getMessage());
            }
        });
    }

    private static List<String> readFile(Path path) throws IOException {
        List<String> content = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.add(line);
            }
        }
        return content;
    }

    private void onDiff(List<String> oldContent, List<String> newContent){
        int newLength = newContent.size();
        int oldLength = oldContent.size();
        for(int i = oldLength;  i < newLength ;i++){
            String newLine = newContent.get(i);
            Pattern pattern = Pattern.compile(".+:\s(<.+>\s.+)$");
            Matcher matcher = pattern.matcher(newLine);
            if (matcher.matches()) {
                sendChat.accept(matcher.group(1));
            }
        }
    }
}
