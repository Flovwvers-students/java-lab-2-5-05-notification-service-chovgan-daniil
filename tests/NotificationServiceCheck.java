import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class NotificationServiceCheck {
    private static final int DUE_YEAR = 2026;
    private static final int DUE_DAY = 13;
    private static final String CLASSROOM_MESSAGE =
            "Перенос пары: Пара перенесена в аудиторию 304";
    private static final String DEADLINE_MESSAGE =
            "Напоминание: Срок сдачи работы „Лабораторная № 5“ — 13 ноября";
    private static final String VALID_ID = "anna";
    private static final String VALID_EMAIL = "anna@example.com";
    private static final String VALID_PHONE = "+7 900 000-00-00";
    private static final String ANNA_NAME = "Анна";
    private static final String BORIS_NAME = "Борис";
    private static final String EXPECTED_MESSAGE = "Заголовок: Тело";
    private static final List<String> EXPECTED_SMS_MESSAGES =
            List.of(EXPECTED_MESSAGE, EXPECTED_MESSAGE);

    private NotificationServiceCheck() {
    }

    public static void main(String[] arguments) {
        checkFormatting();
        checkMissingContacts();
        checkBroadcast();
        System.out.println("Проверки пройдены.");
    }

    private static void checkFormatting() {
        Notification classroomChange = new ClassroomChangeNotification(
                "Перенос пары",
                "304");
        assertEqual(
                CLASSROOM_MESSAGE,
                classroomChange.format(),
                "Текст уведомления о переносе пары");

        LocalDate dueDate = LocalDate.of(DUE_YEAR, Month.NOVEMBER, DUE_DAY);
        Notification deadline = new DeadlineReminderNotification(
                "Напоминание",
                "Лабораторная № 5",
                dueDate);
        assertEqual(
                DEADLINE_MESSAGE,
                deadline.format(),
                "Текст напоминания о сроке сдачи");
    }

    private static void checkMissingContacts() {
        String[] missingValues = {null, "", "   "};
        NotificationChannel emailChannel = new EmailChannel();
        NotificationChannel smsChannel = new SmsChannel();
        NotificationChannel pushChannel = new PushChannel();

        for (String missingValue : missingValues) {
            User missingEmail = new User(
                    VALID_ID,
                    ANNA_NAME,
                    missingValue,
                    VALID_PHONE,
                    Set.of());
            assertDeliveryFails(emailChannel, missingEmail, "Email");

            User missingPhone = new User(
                    VALID_ID,
                    ANNA_NAME,
                    VALID_EMAIL,
                    missingValue,
                    Set.of());
            assertDeliveryFails(smsChannel, missingPhone, "SMS");

            User missingId = new User(
                    missingValue,
                    ANNA_NAME,
                    VALID_EMAIL,
                    VALID_PHONE,
                    Set.of());
            assertDeliveryFails(pushChannel, missingId, "Push");
        }
    }

    private static void assertDeliveryFails(
            NotificationChannel channel,
            User user,
            String caseName) {
        try {
            channel.send(user, CLASSROOM_MESSAGE);
        } catch (NotificationDeliveryException exception) {
            return;
        }

        throw new AssertionError("Ожидалась ошибка доставки: " + caseName);
    }

    private static void checkBroadcast() {
        RecordingNotification notification = new RecordingNotification("Заголовок");
        RecordingChannel emailChannel = new RecordingChannel(EmailChannel.CHANNEL_ID);
        RecordingChannel smsChannel = new RecordingChannel(SmsChannel.CHANNEL_ID);
        smsChannel.failForName(ANNA_NAME);

        User anna = new User(
                VALID_ID,
                ANNA_NAME,
                VALID_EMAIL,
                null,
                Set.of(EmailChannel.CHANNEL_ID, SmsChannel.CHANNEL_ID));
        User boris = new User(
                "boris",
                BORIS_NAME,
                "boris@example.com",
                VALID_PHONE,
                Set.of(SmsChannel.CHANNEL_ID));

        String consoleOutput = captureConsole(() -> new NotificationService().broadcast(
                List.of(anna, boris),
                notification,
                List.of(emailChannel, smsChannel)));

        assertEqual(1, notification.getFormatBodyCalls(), "Число вызовов formatBody()");
        assertEqual(
                List.of(ANNA_NAME),
                emailChannel.getRecipientNames(),
                "Получатели Email");
        assertEqual(
                List.of(ANNA_NAME, BORIS_NAME),
                smsChannel.getRecipientNames(),
                "Получатели SMS");
        assertEqual(
                EXPECTED_SMS_MESSAGES,
                smsChannel.getMessages(),
                "Текст, переданный в SMS");
        assertContains(consoleOutput, ANNA_NAME + ", SMS — ошибка доставки");
        assertContains(consoleOutput, BORIS_NAME + ", Email — пропущено.");
        assertContains(consoleOutput, BORIS_NAME + ", SMS — доставлено.");
    }

    private static String captureConsole(Runnable action) {
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream capturedOutput = new PrintStream(buffer, true, StandardCharsets.UTF_8);

        System.setOut(capturedOutput);

        try {
            action.run();
        } finally {
            System.setOut(originalOutput);
            capturedOutput.close();
        }

        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static void assertEqual(Object expected, Object actual, String description) {
        if (!expected.equals(actual)) {
            throw new AssertionError(
                    description + ": ожидалось " + expected + ", получено " + actual);
        }
    }

    private static void assertContains(String text, String fragment) {
        if (!text.contains(fragment)) {
            throw new AssertionError(
                    "В выводе нет фрагмента \"" + fragment + "\":\n" + text);
        }
    }

    private static final class RecordingNotification extends Notification {
        private int formatBodyCalls;

        private RecordingNotification(String title) {
            super(title);
        }

        private int getFormatBodyCalls() {
            return formatBodyCalls;
        }

        @Override
        protected String formatBody() {
            formatBodyCalls++;
            return "Тело";
        }
    }

    private static final class RecordingChannel implements NotificationChannel {
        private final String channelId;
        private final List<String> recipientNames = new ArrayList<>();
        private final List<String> messages = new ArrayList<>();
        private String failingName;

        private RecordingChannel(String channelId) {
            this.channelId = channelId;
        }

        private List<String> getRecipientNames() {
            return recipientNames;
        }

        private List<String> getMessages() {
            return messages;
        }

        private void failForName(String userName) {
            failingName = userName;
        }

        @Override
        public String id() {
            return channelId;
        }

        @Override
        public void send(User user, String message) throws NotificationDeliveryException {
            recipientNames.add(user.getName());
            messages.add(message);

            if (user.getName().equals(failingName)) {
                throw new NotificationDeliveryException("из-за отсутствующего номера");
            }
        }
    }
}
