public final class SmsChannel implements NotificationChannel {
    public static final String CHANNEL_ID = "SMS";

    @Override
    public String id() {
        return CHANNEL_ID;
    }

    @Override
    public void send(User user, String message) throws NotificationDeliveryException {
        String phone = user.getPhone();

        if (phone == null || phone.isBlank()) {
            throw new NotificationDeliveryException(
                    "из-за отсутствующего номера");
        }

        System.out.printf(
                "  [SMS] %s -> %s: %s%n",
                user.getName(),
                phone,
                message);
    }
}
