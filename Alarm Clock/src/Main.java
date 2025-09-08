import java.time.LocalDateTime;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        AlarmClock alarmClock = new AlarmClock();
        Random random = new Random();

        // 20 Producer threads
        for (int i = 0; i < 3; i++) {
            int id = i;
            new Thread(() -> {
                try {
                    // each producer sets 3 alarms
                    for (int j = 0; j < 3; j++) {
                        Alarm alarm = new Alarm();
                        alarm.setRemainder("Ring Ring Ring");
                        // schedule alarm a few seconds in future
                        alarm.setDateTime(LocalDateTime.now().plusSeconds(5+j));
                        alarmClock.pushAlarm(alarm);
                        Thread.sleep(random.nextInt(500)); // small delay
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }

        // 5 Consumer threads
        for (int i = 0; i < 5; i++) {
            int id = i;
            new Thread(() -> {
                while (true) {
                    alarmClock.startAlarming();
                    try {
                        Thread.sleep(random.nextInt(1000)); // slow down consumption a bit
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "Consumer-" + id).start();
        }
    }
}
