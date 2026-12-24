import java.util.Objects;

public abstract class Notification {
    private final String title;

    protected Notification(String title) {
        Objects.requireNonNull(title, "title");

        if (title.isBlank()) {
            throw new IllegalArgumentException("Заголовок уведомления не должен быть пустым.");
        }

        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public final String format() {
        return title + ": " + formatBody();
    }

    protected abstract String formatBody();
}
