import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Set;

public final class Main {
    private Main() {
    }

    public static void main(String[] arguments) {
        String annaId = "anna";
        String annaName = "Анна";
        String annaEmail = "anna@example.com";
        String annaPhone = null;
        Set<String> annaChannels = Set.of(
                EmailChannel.CHANNEL_ID,
                SmsChannel.CHANNEL_ID);
        User anna = new User(annaId, annaName, annaEmail, annaPhone, annaChannels);

        String borisId = "boris";
        String borisName = "Борис";
        String borisEmail = "boris@example.com";
        String borisPhone = "+7 900 000-00-00";
        Set<String> borisChannels = Set.of(
                SmsChannel.CHANNEL_ID,
                PushChannel.CHANNEL_ID);
        User boris = new User(borisId, borisName, borisEmail, borisPhone, borisChannels);

        List<User> users = List.of(anna, boris);
        NotificationService service = new NotificationService();

        String classroomChangeTitle = "Перенос пары";
        String newRoomNumber = "304";
        Notification classroomChange = new ClassroomChangeNotification(
                classroomChangeTitle,
                newRoomNumber);
        System.out.println("Запуск 1: перенос пары (Email, SMS)");
        service.broadcast(
                users,
                classroomChange,
                List.of(new EmailChannel(), new SmsChannel()));

        String deadlineTitle = "Напоминание";
        String workTitle = "Лабораторная № 5";
        int dueYear = 2026;
        int dueDay = 13;
        LocalDate dueDate = LocalDate.of(dueYear, Month.NOVEMBER, dueDay);
        Notification deadline = new DeadlineReminderNotification(
                deadlineTitle,
                workTitle,
                dueDate);
        System.out.println();
        System.out.println("Запуск 2: срок сдачи (Email, SMS, Push)");
        service.broadcast(
                users,
                deadline,
                List.of(new EmailChannel(), new SmsChannel(), new PushChannel()));
    }
}
