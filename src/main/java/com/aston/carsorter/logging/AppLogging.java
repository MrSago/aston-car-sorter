package com.aston.carsorter.logging;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/** Настраивает общий вывод событий приложения через стандартный JUL. */
public final class AppLogging {
    private static final String LOGGER_NAME = "com.aston.carsorter";
    private static final int LOG_FILE_LIMIT = 1_048_576;
    private static final int LOG_FILE_COUNT = 3;
    private static final Logger LOGGER = Logger.getLogger(LOGGER_NAME);
    private static final List<Handler> OWNED_HANDLERS = new ArrayList<>();
    private static boolean initialized;
    private static Level previousLevel;
    private static boolean previousUseParentHandlers;

    private AppLogging() {}

    /** Инициализирует журналы в каталоге {@code logs} рабочего каталога приложения. */
    public static synchronized void initialize() {
        initialize(Path.of("logs"));
    }

    /**
     * Инициализирует консольный и ротируемый файловый журналы.
     * Повторный вызов до {@link #close()} не добавляет обработчики.
     *
     * @param directory каталог файлового журнала; null недопустим
     */
    public static synchronized void initialize(Path directory) {
        Path logDirectory = Objects.requireNonNull(directory, "directory");
        if (initialized) {
            return;
        }

        previousLevel = LOGGER.getLevel();
        previousUseParentHandlers = LOGGER.getUseParentHandlers();
        LOGGER.setUseParentHandlers(false);
        LOGGER.setLevel(Level.FINE);
        initialized = true;

        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.INFO);
        consoleHandler.setFormatter(new AppFormatter());
        addOwnedHandler(consoleHandler);

        FileHandler fileHandler = null;
        try {
            Files.createDirectories(logDirectory);
            String pattern = logDirectory.resolve("app-%g.log").toString();
            fileHandler = new FileHandler(pattern, LOG_FILE_LIMIT, LOG_FILE_COUNT, true);
            fileHandler.setEncoding(StandardCharsets.UTF_8.name());
            fileHandler.setLevel(Level.FINE);
            fileHandler.setFormatter(new AppFormatter());
            addOwnedHandler(fileHandler);
            fileHandler = null;
        } catch (IOException | SecurityException exception) {
            if (fileHandler != null) {
                fileHandler.close();
            }
            LOGGER.log(
                    Level.SEVERE,
                    "Файловый журнал недоступен; работа продолжается с консольным выводом",
                    exception);
        }
    }

    /** Закрывает только созданные конфигуратором обработчики и восстанавливает параметры логгера. */
    public static synchronized void close() {
        if (!initialized) {
            return;
        }

        for (Handler handler : OWNED_HANDLERS) {
            LOGGER.removeHandler(handler);
            handler.close();
        }
        OWNED_HANDLERS.clear();
        LOGGER.setLevel(previousLevel);
        LOGGER.setUseParentHandlers(previousUseParentHandlers);
        initialized = false;
    }

    private static void addOwnedHandler(Handler handler) {
        LOGGER.addHandler(handler);
        OWNED_HANDLERS.add(handler);
    }

    private static final class AppFormatter extends Formatter {
        private static final DateTimeFormatter TIMESTAMP_FORMAT =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT)
                        .withZone(ZoneId.systemDefault());

        @Override
        public String format(LogRecord record) {
            String source = record.getSourceClassName();
            if (source == null || source.isBlank()) {
                source = record.getLoggerName();
            }

            StringBuilder result = new StringBuilder()
                    .append(TIMESTAMP_FORMAT.format(record.getInstant()))
                    .append(' ')
                    .append(String.format(Locale.ROOT, "%-5s", record.getLevel().getName()))
                    .append(' ')
                    .append(source == null ? LOGGER_NAME : source)
                    .append(" - ")
                    .append(formatMessage(record))
                    .append(System.lineSeparator());

            if (record.getThrown() != null) {
                StringWriter stackTrace = new StringWriter();
                record.getThrown().printStackTrace(new PrintWriter(stackTrace));
                result.append(stackTrace);
                if (!stackTrace.toString().endsWith(System.lineSeparator())) {
                    result.append(System.lineSeparator());
                }
            }
            return result.toString();
        }
    }
}
