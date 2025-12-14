import java.util.ArrayList;
import java.util.List;

public class AppointmentManager {

    private static AppointmentManager instance;
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<AppointmentObserver> observers = new ArrayList<>();

    private AppointmentManager() {
    }

    public static AppointmentManager getInstance() {
        if (instance == null) {
            instance = new AppointmentManager();
        }
        return instance;
    }

    public void addObserver(AppointmentObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (AppointmentObserver o : observers) {
            o.onAppointmentListChanged();
        }
    }

    public void addAppointment(Appointment a) {
        appointments.add(a);
        notifyObservers();
    }

    public void updateStatus(int id, String newStatus) {
        for (Appointment a : appointments) {
            if (a.getId() == id) {
                a.setStatus(newStatus);
                break;
            }
        }
        notifyObservers();
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public List<Appointment> filterByStatus(String status) {
        if (status == null || status.equalsIgnoreCase("All"))
            return appointments;
        List<Appointment> filtered = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getStatus().equalsIgnoreCase(status))
                filtered.add(a);
        }
        return filtered;
    }
}