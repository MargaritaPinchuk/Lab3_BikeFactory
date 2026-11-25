package bikefactory.gui;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Window;

public final class BackgroundTask {
    private BackgroundTask() {
    }

    public static void run(Window owner, JLabel statusLabel, String runningText,
                            Component[] toDisable, Work work, Runnable onSuccess) {
        setEnabled(toDisable, false);
        statusLabel.setText(runningText);

        Thread worker = new Thread(() -> {
            Throwable failure = null;
            try {
                work.run();
            } catch (Throwable t) {
                failure = t;
            }
            Throwable finalFailure = failure;
            SwingUtilities.invokeLater(() -> {
                setEnabled(toDisable, true);
                if (finalFailure == null) {
                    statusLabel.setText("Готово: " + runningText.toLowerCase());
                    if (onSuccess != null) {
                        onSuccess.run();
                    }
                } else {
                    statusLabel.setText("Ошибка при операции: " + runningText.toLowerCase());
                    JOptionPane.showMessageDialog(owner,
                            finalFailure.getMessage() == null
                                    ? finalFailure.toString() : finalFailure.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            });
        }, "bikefactory-io-thread");
        worker.setDaemon(true);
        worker.start();
    }

    private static void setEnabled(Component[] components, boolean enabled) {
        for (Component component : components) {
            component.setEnabled(enabled);
        }
    }

    @FunctionalInterface
    public interface Work {
        void run() throws Exception;
    }
}
