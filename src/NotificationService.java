import java.util.List;
import java.util.Objects;

public final class NotificationService {
    public void broadcast(
            List<User> users,
            Notification notification,
            List<NotificationChannel> channels) {
        Objects.requireNonNull(users, "users");
        Objects.requireNonNull(notification, "notification");
        Objects.requireNonNull(channels, "channels");

        String message = notification.format();

        for (User user : users) {
            for (NotificationChannel channel : channels) {
                deliverToChannel(user, channel, message);
            }
        }
    }

    private void deliverToChannel(User user, NotificationChannel channel, String message) {
        String channelId = channel.id();

        if (!user.isNotificationEnabled(channelId)) {
            System.out.printf("%s, %s — пропущено.%n", user.getName(), channelId);
            return;
        }

        try {
            channel.send(user, message);
            System.out.printf("%s, %s — доставлено.%n", user.getName(), channelId);
        } catch (NotificationDeliveryException exception) {
            System.out.printf(
                    "%s, %s — ошибка доставки %s.%n",
                    user.getName(),
                    channelId,
                    exception.getMessage());
        }
    }
}
