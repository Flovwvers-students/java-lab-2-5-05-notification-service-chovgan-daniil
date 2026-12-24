public final class EmailChannel implements NotificationChannel {
    public static final String CHANNEL_ID = "Email";

    @Override
    public String id() {
        return CHANNEL_ID;
    }

    @Override
    public void send(User user, String message) throws NotificationDeliveryException {
        String email = user.getEmail();

        if (email == null || email.isBlank()) {
            throw new NotificationDeliveryException(
                    "из-за отсутствующего адреса электронной почты");
        }

        System.out.printf(
                "  [Email] %s -> %s: %s%n",
                user.getName(),
                email,
                message);
    }
}
