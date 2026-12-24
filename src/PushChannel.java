public final class PushChannel implements NotificationChannel {
    public static final String CHANNEL_ID = "Push";

    @Override
    public String id() {
        return CHANNEL_ID;
    }

    @Override
    public void send(User user, String message) throws NotificationDeliveryException {
        String userId = user.getId();

        if (userId == null || userId.isBlank()) {
            throw new NotificationDeliveryException(
                    "из-за отсутствующего идентификатора пользователя");
        }

        System.out.printf(
                "  [Push] %s -> %s: %s%n",
                user.getName(),
                userId,
                message);
    }
}
