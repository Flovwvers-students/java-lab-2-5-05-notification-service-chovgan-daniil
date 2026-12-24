import java.util.Objects;

public final class ClassroomChangeNotification extends Notification {
    private final String roomNumber;

    public ClassroomChangeNotification(String title, String roomNumber) {
        super(title);
        Objects.requireNonNull(roomNumber, "roomNumber");

        if (roomNumber.isBlank()) {
            throw new IllegalArgumentException("Номер аудитории не должен быть пустым.");
        }

        this.roomNumber = roomNumber;
    }

    @Override
    protected String formatBody() {
        return "Пара перенесена в аудиторию " + roomNumber;
    }
}
