package bikefactory.storage;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

public class DataFileConnectionTest {

    @After
    public void tearDown() {
        DataFileConnection.resetForTests();
    }

    @Test
    public void getInstance_calledTwiceWithSameFile_returnsSameObject() {
        DataFileConnection first = DataFileConnection.getInstance("singleton-test.txt");
        DataFileConnection second = DataFileConnection.getInstance("singleton-test.txt");
        assertSame(first, second);
    }

    @Test
    public void getInstance_withoutArguments_returnsExistingConnection() {
        DataFileConnection created = DataFileConnection.getInstance("singleton-test.txt");
        DataFileConnection fetched = DataFileConnection.getInstance();
        assertSame(created, fetched);
    }

    @Test
    public void getInstance_fileNameIsRemembered() {
        DataFileConnection connection = DataFileConnection.getInstance("singleton-test.txt");
        assertEquals("singleton-test.txt", connection.getFileName());
        assertEquals("singleton-test.txt", connection.getReader().getFileName());
        assertEquals("singleton-test.txt", connection.getWriter().getFileName());
    }

    @Test
    public void getInstance_withDifferentFileNameAfterInit_throws() {
        DataFileConnection.getInstance("singleton-test.txt");
        assertThrows(IllegalStateException.class,
                () -> DataFileConnection.getInstance("another-file.txt"));
    }

    @Test
    public void getInstance_withoutPriorInitialization_throws() {
        assertThrows(IllegalStateException.class, DataFileConnection::getInstance);
    }

    @Test
    public void resetForTests_allowsReinitializationWithNewFile() {
        DataFileConnection first = DataFileConnection.getInstance("singleton-test.txt");
        DataFileConnection.resetForTests();
        DataFileConnection second = DataFileConnection.getInstance("another-file.txt");
        assertEquals("another-file.txt", second.getFileName());
    }
}
