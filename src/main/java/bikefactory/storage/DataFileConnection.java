package bikefactory.storage;

import bikefactory.io.TxtFileReader;
import bikefactory.io.TxtFileWriter;

public final class DataFileConnection {
    private static DataFileConnection instance;

    private final String fileName;
    private final TxtFileReader reader;
    private final TxtFileWriter writer;

    private DataFileConnection(String fileName) {
        this.fileName = fileName;
        this.reader = new TxtFileReader(fileName);
        this.writer = new TxtFileWriter(fileName);
    }

    public static synchronized DataFileConnection getInstance(String fileName) {
        if (instance == null) {
            instance = new DataFileConnection(fileName);
        } else if (!instance.fileName.equals(fileName)) {
            throw new IllegalStateException(
                    "DataFileConnection уже подключён к файлу '" + instance.fileName
                            + "', повторная инициализация с другим файлом ('" + fileName + "') не допускается");
        }
        return instance;
    }

    public static synchronized DataFileConnection getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "DataFileConnection ещё не инициализирован - сначала вызовите getInstance(fileName)");
        }
        return instance;
    }

    public String getFileName() {
        return fileName;
    }

    public TxtFileReader getReader() {
        return reader;
    }

    public TxtFileWriter getWriter() {
        return writer;
    }

    public static synchronized void resetForTests() {
        instance = null;
    }
}
