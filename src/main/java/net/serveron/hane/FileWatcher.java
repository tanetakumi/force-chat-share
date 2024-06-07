package net.serveron.hane;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileWatcher {

    private final Path filePath;
    private WatchService watchService;
    private final ExecutorService executorService;
    private final JDAManager jdaManager;


    public FileWatcher(Path path, JDAManager jdaManager){
        this.filePath = path;
        this.jdaManager = jdaManager;
        executorService = Executors.newSingleThreadExecutor();
    }

    public void shutdown()  {
        try {
            executorService.shutdown();
            watchService.close();
        } catch (IOException e) {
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
                ForceChatShare.getLogger().error(e.getMessage());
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

    private final Pattern chatPattern = Pattern.compile(".+:\s(<.+>\s.+)$");
    // private final Pattern startPattern = Pattern.compile(".+Done\s\\(.+\\)!\sFor\shelp.+$");
    private void onDiff(List<String> oldContent, List<String> newContent){

        int newLength = newContent.size();
        int oldLength = oldContent.size();
        for(int i = oldLength;  i < newLength ;i++){
            String newLine = newContent.get(i);

            Matcher matcher = chatPattern.matcher(newLine);
            if (matcher.matches()) {
                jdaManager.sendMessage(matcher.group(1));
            } else {
                if(newLine.contains("Stopping the server")){
                    jdaManager.stopMessage();
                    ForceChatShare.serverStarted = false;
                } else if(newLine.contains("For help, type \"help\" or \"?\"")){
                    jdaManager.startMessage();
                    ForceChatShare.serverStarted = true;
                } else {
                    joinOrLeftCheck(newLine);
                }
            }
        }
    }

    private final Pattern joinOrLeftPattern = Pattern.compile(".+: (.+) (joined|left) the game$");
    private void joinOrLeftCheck(String line){
        Matcher matcher = joinOrLeftPattern.matcher(line);
        if(matcher.matches()){
            if(matcher.group(2).equals("joined")){
                jdaManager.sendJoinMessage(matcher.group(1));
            } else if(matcher.group(2).equals("left")){
                jdaManager.sendLeaveMessage(matcher.group(1));
            }
        }
    }
}
