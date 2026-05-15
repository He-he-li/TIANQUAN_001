package com.example.auth_data_01.util;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestLogUtil {

    private static final String BASE_LOG_DIR = "src/test/resources/test-logs/";
    private static final DateTimeFormatter FOLDER_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter FILE_FORMATTER = DateTimeFormatter.ofPattern("HHmmss_SSS");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private static String currentTestRunFolder = null;

    public static synchronized String getCurrentTestRunFolder() {
        if (currentTestRunFolder == null) {
            String timestamp = LocalDateTime.now().format(FOLDER_FORMATTER);
            currentTestRunFolder = BASE_LOG_DIR + timestamp;
            try {
                Files.createDirectories(Paths.get(currentTestRunFolder));
                System.out.println("📁 测试日志目录: " + Paths.get(currentTestRunFolder).toAbsolutePath());
            } catch (IOException e) {
                System.err.println("❌ 创建日志目录失败: " + e.getMessage());
            }
        }
        return currentTestRunFolder;
    }

    public static void saveTestLog(String testName, String requestInfo, String responseInfo, long duration) {
        String folder = getCurrentTestRunFolder();
        String timestamp = LocalDateTime.now().format(FILE_FORMATTER);
        String fileName = "log_" + testName + "_" + timestamp + ".txt";
        Path filePath = Paths.get(folder, fileName);

        StringBuilder logContent = new StringBuilder();
        logContent.append("========================================\n");
        logContent.append("测试用例: ").append(testName).append("\n");
        logContent.append("执行时间: ").append(LocalDateTime.now().format(TIME_FORMATTER)).append("\n");
        logContent.append("耗时: ").append(duration).append(" ms\n");
        logContent.append("========================================\n\n");

        logContent.append("【请求信息】\n");
        logContent.append(requestInfo).append("\n\n");

        logContent.append("【响应信息】\n");
        logContent.append(responseInfo).append("\n\n");

        logContent.append("========================================\n");

        try (FileWriter writer = new FileWriter(filePath.toFile())) {
            writer.write(logContent.toString());
            System.out.println("✅ 日志已保存: " + filePath.getFileName());
        } catch (IOException e) {
            System.err.println("❌ 保存日志失败: " + e.getMessage());
        }
    }
    
    public static void resetTestRunFolder() {
        currentTestRunFolder = null;
    }
}