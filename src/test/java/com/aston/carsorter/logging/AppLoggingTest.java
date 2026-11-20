package com.aston.carsorter.logging;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppLoggingTest {
    private static final AtomicInteger LOGGER_SEQUENCE = new AtomicInteger();

    @TempDir Path temporaryDirectory;

    @BeforeEach
    void closePreviousConfiguration() {
        AppLogging.close();
    }

    @AfterEach
    void restoreLoggingConfiguration() {
        AppLogging.close();
    }

    @Test
    void initializationCreatesRotatingFile() throws IOException {
        AppLogging.initialize(temporaryDirectory);

        AppLogging.close();

        assertTrue(Files.isRegularFile(temporaryDirectory.resolve("app-0.log")));
    }

    @Test
    void infoMessageIsWrittenToFile() throws IOException {
        AppLogging.initialize(temporaryDirectory);
        Logger.getLogger("com.aston.carsorter.application.CarApplication").info("Событие INFO");

        AppLogging.close();

        assertTrue(readLog(temporaryDirectory).contains("Событие INFO"));
    }

    @Test
    void fineMessageIsWrittenToFile() throws IOException {
        AppLogging.initialize(temporaryDirectory);
        testLogger().fine("Событие FINE");

        AppLogging.close();

        assertTrue(readLog(temporaryDirectory).contains("FINE  "));
        assertTrue(readLog(temporaryDirectory).contains("Событие FINE"));
    }

    @Test
    void severeMessageContainsExceptionAndStack() throws IOException {
        AppLogging.initialize(temporaryDirectory);
        IllegalStateException exception = new IllegalStateException("Причина ошибки");
        testLogger().log(Level.SEVERE, "Ошибка операции", exception);

        AppLogging.close();

        String log = readLog(temporaryDirectory);
        assertTrue(log.contains("Ошибка операции"));
        assertTrue(log.contains("java.lang.IllegalStateException: Причина ошибки"));
        assertTrue(log.contains("AppLoggingTest"));
    }

    @Test
    void formattedMessageContainsTimestampLevelSourceAndText() throws IOException {
        AppLogging.initialize(temporaryDirectory);
        testLogger().info("Проверка формата");

        AppLogging.close();

        String log = readLog(temporaryDirectory);
        assertTrue(log.matches("(?s).*\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} INFO  "
                + "com\\.aston\\.carsorter\\.logging\\.AppLoggingTest - Проверка формата\\R.*"));
    }

    @Test
    void repeatedInitializationDoesNotAddHandlers() {
        Logger applicationLogger = Logger.getLogger("com.aston.carsorter");
        int initialHandlerCount = applicationLogger.getHandlers().length;
        Level originalLevel = applicationLogger.getLevel();
        boolean originalUseParentHandlers = applicationLogger.getUseParentHandlers();

        AppLogging.initialize(temporaryDirectory);
        int configuredHandlerCount = applicationLogger.getHandlers().length;
        AppLogging.initialize(temporaryDirectory.resolve("ignored"));

        assertEquals(initialHandlerCount + 2, configuredHandlerCount);
        assertEquals(configuredHandlerCount, applicationLogger.getHandlers().length);

        AppLogging.close();

        assertEquals(originalLevel, applicationLogger.getLevel());
        assertEquals(originalUseParentHandlers, applicationLogger.getUseParentHandlers());
    }

    @Test
    void rotationKeepsAtMostThreeFiles() throws IOException {
        AppLogging.initialize(temporaryDirectory);
        String largeRecord = "x".repeat(300_000);
        Logger logger = testLogger();
        for (int index = 0; index < 10; index++) {
            logger.fine(largeRecord);
        }

        AppLogging.close();

        try (var paths = Files.list(temporaryDirectory)) {
            List<Path> logFiles = paths
                    .filter(path -> path.getFileName().toString().matches("app-\\d+\\.log"))
                    .toList();
            assertTrue(logFiles.size() > 1);
            assertTrue(logFiles.size() <= 3);
        }
    }

    @Test
    void closeAllowsReinitializationAndReleasesFiles() throws IOException {
        Path firstDirectory = temporaryDirectory.resolve("first");
        Path secondDirectory = temporaryDirectory.resolve("second");

        AppLogging.initialize(firstDirectory);
        testLogger().info("Первый запуск");
        AppLogging.close();
        AppLogging.initialize(secondDirectory);
        testLogger().info("Повторный запуск");
        AppLogging.close();

        assertTrue(Files.isRegularFile(firstDirectory.resolve("app-0.log")));
        assertTrue(Files.isRegularFile(secondDirectory.resolve("app-0.log")));
        try (var paths = Files.list(firstDirectory)) {
            assertFalse(paths.anyMatch(path -> path.toString().endsWith(".lck")));
        }
    }

    @Test
    void rootLoggerConfigurationIsUnchanged() {
        Logger rootLogger = Logger.getLogger("");
        Level originalLevel = rootLogger.getLevel();
        boolean originalUseParentHandlers = rootLogger.getUseParentHandlers();
        Handler[] originalHandlers = rootLogger.getHandlers();

        AppLogging.initialize(temporaryDirectory);
        AppLogging.close();

        assertEquals(originalLevel, rootLogger.getLevel());
        assertEquals(originalUseParentHandlers, rootLogger.getUseParentHandlers());
        assertArrayEquals(originalHandlers, rootLogger.getHandlers());
    }

    @Test
    void fileFailureKeepsConsoleLoggingAvailable() throws IOException {
        Path pathOccupiedByFile = temporaryDirectory.resolve("not-a-directory");
        Files.writeString(pathOccupiedByFile, "занятый путь", StandardCharsets.UTF_8);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalError = System.err;
        PrintStream capturedError = new PrintStream(output, true, StandardCharsets.UTF_8);
        try {
            System.setErr(capturedError);
            AppLogging.initialize(pathOccupiedByFile);
            testLogger().info("Консоль остаётся доступной");
            AppLogging.close();
        } finally {
            AppLogging.close();
            System.setErr(originalError);
            capturedError.close();
        }

        String consoleLog = output.toString(StandardCharsets.UTF_8);
        assertTrue(consoleLog.contains("Файловый журнал недоступен"));
        assertTrue(consoleLog.contains("FileAlreadyExistsException"));
        assertTrue(consoleLog.contains("Консоль остаётся доступной"));
    }

    private static Logger testLogger() {
        return Logger.getLogger("com.aston.carsorter.logging.test" + LOGGER_SEQUENCE.incrementAndGet());
    }

    private static String readLog(Path directory) throws IOException {
        try (var paths = Files.list(directory)) {
            StringBuilder content = new StringBuilder();
            for (Path path : paths.filter(item -> item.getFileName().toString().matches("app-\\d+\\.log"))
                    .toList()) {
                content.append(Files.readString(path, StandardCharsets.UTF_8));
            }
            return content.toString();
        }
    }
}
