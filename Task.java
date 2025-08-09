
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task {
    private String title;
    private String description;
    private LocalDateTime dateTime;

    public Task(String title, String description, LocalDateTime dateTime) {
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDateTime() { return dateTime; }

    public String toCSV() {
        return title + "," + description + "," + dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    public static Task fromCSV(String csvLine) {
        String[] parts = csvLine.split(",", 3);
        if (parts.length < 3) return null;
        return new Task(parts[0], parts[1], LocalDateTime.parse(parts[2], DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }
}
