import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class AlarmClock {
    private final List<Alarm> alarms = new ArrayList<>();

    private final Semaphore vacantSeats = new Semaphore(5);
    private final Semaphore filledSeats = new Semaphore(0);

    public void pushAlarm(Alarm alarm) {
        try {
            vacantSeats.acquire(); // wait for space
            if (alarm.getDateTime().isAfter(LocalDateTime.now())) {
                synchronized (alarms) { // only protect list access
                    alarms.add(alarm);
                    System.out.println("new Alarm is added");
                }
                filledSeats.release(); // signal consumer
            } else {
                vacantSeats.release(); // release back since not used
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void startAlarming() {
        try {
            filledSeats.acquire(); // wait until at least one alarm exists
            Alarm alarm;
            synchronized (alarms) { // protect list access
                alarm = alarms.remove(alarms.size() - 1); //currently this logic is wrong, only when time is over alarm should be removed
            }
            System.out.println("Alarm triggered :- " + alarm.getRemainder());
            vacantSeats.release(); // free a slot
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
