import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.border.EmptyBorder;
import javax.swing.SpinnerDateModel;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Calendar;

class Task {
    String description;
    String dateTime; // yyyy-MM-dd HH:mm

    public Task(String description, String dateTime) {
        this.description = description;
        this.dateTime = dateTime;
    }
}

class ReminderService {
    private Timer timer = new Timer(true);

    public void schedule(Task task) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime taskTime = LocalDateTime.parse(task.dateTime, formatter);
            long delay = java.time.Duration.between(LocalDateTime.now(), taskTime).toMillis();
            if (delay > 0) {
                timer.schedule(new TimerTask() {
                    public void run() {
                        JOptionPane.showMessageDialog(null, "Reminder: " + task.description);
                    }
                }, delay);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

public class Main {
    private JFrame frame;
    private JTextField taskField;
    private JSpinner dateSpinner, timeSpinner;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Task> tasks = new ArrayList<>();
    private ReminderService reminderService = new ReminderService();

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public Main() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }

        frame = new JFrame("Task Reminder with Alarm");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(650, 420);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add New Task"));
        inputPanel.setBackground(new Color(245, 248, 255));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel taskLabel = new JLabel("Task:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(taskLabel, gbc);

        taskField = new JTextField(20);
        taskField.setToolTipText("Enter your task description");
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        inputPanel.add(taskField, gbc);

        JLabel dateLabel = new JLabel("Date:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        inputPanel.add(dateLabel, gbc);

        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setToolTipText("Pick a date");
        gbc.gridx = 1;
        gbc.gridy = 1;
        inputPanel.add(dateSpinner, gbc);

        JLabel timeLabel = new JLabel("Time:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(timeLabel, gbc);

        timeSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(timeSpinner, "HH:mm");
        timeSpinner.setEditor(timeEditor);
        timeSpinner.setToolTipText("Pick a time");
        gbc.gridx = 1;
        gbc.gridy = 2;
        inputPanel.add(timeSpinner, gbc);

        JButton addButton = new JButton("Add Task", UIManager.getIcon("FileView.fileIcon"));
        addButton.setToolTipText("Add the task to the list");
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridheight = 2;
        inputPanel.add(addButton, gbc);

        tableModel = new DefaultTableModel(new String[] { "Task", "Date & Time" }, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setToolTipText("Your scheduled tasks");

        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(300);
        columnModel.getColumn(1).setPreferredWidth(150);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton deleteButton = new JButton("Delete Selected Task", UIManager.getIcon("FileView.hardDriveIcon"));
        deleteButton.setToolTipText("Delete the selected task");
        bottomPanel.add(deleteButton);

        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        // Load tasks
        loadTasks();

        // Add Task
        addButton.addActionListener(e -> {
            String taskDesc = taskField.getText().trim();
            Date date = (Date) dateSpinner.getValue();
            Date time = (Date) timeSpinner.getValue();

            if (!taskDesc.isEmpty()) {
                Calendar dateCal = Calendar.getInstance();
                dateCal.setTime(date);
                Calendar timeCal = Calendar.getInstance();
                timeCal.setTime(time);

                // Combine date and time
                dateCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
                dateCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
                dateCal.set(Calendar.SECOND, 0);
                dateCal.set(Calendar.MILLISECOND, 0);

                LocalDateTime dateTime = LocalDateTime.ofInstant(dateCal.toInstant(), dateCal.getTimeZone().toZoneId());
                String fullDateTime = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

                Task task = new Task(taskDesc, fullDateTime);
                tasks.add(task);
                tableModel.addRow(new Object[] { taskDesc, fullDateTime });
                reminderService.schedule(task);
                saveTasks();
                taskField.setText("");
            } else {
                JOptionPane.showMessageDialog(frame, "Please fill in the task description.");
            }
        });

        // Delete Task
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                tasks.remove(selectedRow);
                tableModel.removeRow(selectedRow);
                saveTasks();
            } else {
                JOptionPane.showMessageDialog(frame, "Select a task to delete.");
            }
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void saveTasks() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("tasks.txt"))) {
            for (Task t : tasks) {
                writer.write(t.description + ";" + t.dateTime);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadTasks() {
        File file = new File("tasks.txt");
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(";");
                    if (parts.length == 2) {
                        Task task = new Task(parts[0], parts[1]);
                        tasks.add(task);
                        tableModel.addRow(new Object[] { task.description, task.dateTime });
                        reminderService.schedule(task);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}