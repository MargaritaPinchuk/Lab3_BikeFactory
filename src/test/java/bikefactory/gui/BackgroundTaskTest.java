package bikefactory.gui;

import org.junit.Test;

import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.Component;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BackgroundTaskTest {

    @Test
    public void run_executesWorkOnDifferentThread() throws InterruptedException {
        JLabel status = new JLabel();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Thread> workThread = new AtomicReference<>();
        Thread callingThread = Thread.currentThread();

        BackgroundTask.run(new JFrame(), status, "Выполняется...", new Component[0],
                () -> workThread.set(Thread.currentThread()),
                latch::countDown);

        assertTrue("onSuccess не был вызван вовремя", latch.await(5, TimeUnit.SECONDS));
        assertFalse(workThread.get() == callingThread);
        assertEquals("Готово: выполняется...", status.getText());
    }

    @Test
    public void run_onFailure_reEnablesComponentsAndKeepsStatusInformative() throws InterruptedException {
        JLabel status = new JLabel();
        CountDownLatch latch = new CountDownLatch(1);
        java.awt.Button button = new java.awt.Button();
        button.setEnabled(true);

        BackgroundTask.run(null, status, "Опасная операция...", new Component[]{button},
                () -> {
                    throw new RuntimeException("искусственная ошибка");
                },
                null);

        // Ждём, пока EDT обработает завершение фонового потока.
        long deadline = System.currentTimeMillis() + 5000;
        while (status.getText().equals("Опасная операция...") && System.currentTimeMillis() < deadline) {
            Thread.sleep(50);
        }
        assertTrue(status.getText().startsWith("Ошибка"));
        assertTrue(button.isEnabled());
    }
}
