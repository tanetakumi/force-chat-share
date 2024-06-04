package net.serveron.hane.utils;

import net.serveron.hane.ForceChatShare;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class Executor {
    public static CompletableFuture<Void> asyncExecuteScript(String[] script, Consumer<String> handleMessage){
        return asyncExecuteScript(script, handleMessage, false);
    }
    public static CompletableFuture<Void> asyncExecuteScript(String[] script, Consumer<String> handleMessage, boolean unify){
        return CompletableFuture.runAsync(() -> {
            try {
                ForceChatShare.getLogger().info(Arrays.toString(script));
                ProcessBuilder processBuilder = new ProcessBuilder(script);
                processBuilder.redirectErrorStream(true);
                Process process = processBuilder.start();
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

                // 現在時間を取得
                long preTime = System.currentTimeMillis();

                // StringBuilder, Stringを用意
                StringBuilder sb = new StringBuilder();
                String line;

                // while ループ
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");

                    if(!unify){
                        // 前回出力時間から1秒たったら次の出力を実行できる
                        if(System.currentTimeMillis() - preTime > 1000){
                            // handleMessage.accept(sb.length() > 1023 ? sb.substring(0, 1023) + "...": sb.toString());
                            handleMessage.accept(sb.deleteCharAt(sb.length() - 1).toString());
                            // StringBuilderの要素をすべて破棄、実行した時間に現在の時間を代入
                            sb.setLength(0);
                            preTime = System.currentTimeMillis();
                        }
                    }

                }
                if(!sb.isEmpty()) {
                    handleMessage.accept(sb.deleteCharAt(sb.length() - 1).toString());
                }
                process.waitFor();
                process.destroy();
                ForceChatShare.getLogger().info("process finished");
            } catch (IOException | InterruptedException ex) {
                ForceChatShare.getLogger().error(ex.getMessage());
            }
        });
    }

    public static void executeScript(String[] script, Consumer<String> handleMessage, int interval){
        try {
            ForceChatShare.getLogger().info(Arrays.toString(script));
            ProcessBuilder processBuilder = new ProcessBuilder(script);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            // 現在時間を取得
            long preTime = System.currentTimeMillis();

            // StringBuilder, Stringを用意
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");

                // 前回出力時間から1秒たったら次の出力を実行できる
                if(System.currentTimeMillis() - preTime > interval){

                    handleMessage.accept(sb.deleteCharAt(sb.length() - 1).toString());
                    // StringBuilderの要素をすべて破棄、実行した時間に現在の時間を代入
                    sb.setLength(0);
                    preTime = System.currentTimeMillis();
                }
            }
            if(!sb.isEmpty()) {
                handleMessage.accept(sb.deleteCharAt(sb.length() - 1).toString());
            }
            process.waitFor();
            process.destroy();
            ForceChatShare.getLogger().info("process finished");
        } catch (IOException | InterruptedException ex) {
            ForceChatShare.getLogger().error(ex.getMessage());
        }
    }

    public static String executeScript(String[] script){
        try {
            ForceChatShare.getLogger().info(Arrays.toString(script));
            ProcessBuilder processBuilder = new ProcessBuilder(script);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            process.waitFor();
            process.destroy();
            ForceChatShare.getLogger().info("process finished");
            return !sb.isEmpty() ? sb.deleteCharAt(sb.length() - 1).toString() : "null";
        } catch (IOException | InterruptedException ex) {
            ForceChatShare.getLogger().error(ex.getMessage());
            return "error";
        }
    }
}
