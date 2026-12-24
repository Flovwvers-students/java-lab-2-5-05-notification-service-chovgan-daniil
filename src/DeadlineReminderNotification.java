import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

public final class DeadlineReminderNotification extends Notification {
    private static final DateTimeFormatter DAY_MONTH_FORMATTER =
            DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru"));

    private final String workTitle;
    private final LocalDate dueDate;

    public DeadlineReminderNotification(String title, String workTitle, LocalDate dueDate) {
        super(title);
        Objects.requireNonNull(workTitle, "workTitle");
        Objects.requireNonNull(dueDate, "dueDate");

        if (workTitle.isBlank()) {
            throw new IllegalArgumentException("Название работы не должно быть пустым.");
        }

        this.workTitle = workTitle;
        this.dueDate = dueDate;
    }

    @Override
    protected String formatBody() {
        return "Срок сдачи работы „" + workTitle + "“ — " + DAY_MONTH_FORMATTER.format(dueDate);
    }
}
