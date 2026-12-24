import java.util.Objects;
import java.util.Set;

public final class User {
    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    private final Set<String> enabledChannels;

    public User(
            String id,
            String name,
            String email,
            String phone,
            Set<String> enabledChannels) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(enabledChannels, "enabledChannels");

        if (name.isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не должно быть пустым.");
        }

        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.enabledChannels = Set.copyOf(enabledChannels);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isNotificationEnabled(String channelId) {
        return channelId != null && enabledChannels.contains(channelId);
    }
}
