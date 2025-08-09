
import javax.swing.*;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;

public class ReminderService {
    public static void scheduleReminder(Task task) {
        long delay = Duration.between(LocalDateTime.now(), task.getDateTime()).toMillis();
        if (delay < 0) return;

        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            public void run() {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(null,
                        "⏰ Reminder: " + task.getTitle() + "\n" + task.getDescription(),
                        "Task Reminder",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }, delay);
    }
}
