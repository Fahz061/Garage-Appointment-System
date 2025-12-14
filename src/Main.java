import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        MainController controller = new MainController();
        MainView view = new MainView();

        // Track open Appointment windows
        List<AppointmentUi> openUis = new ArrayList<>();

        Locale locale = view.getCurrentLocale();
        ResourceBundle messages = ResourceBundle.getBundle("resources.messages", locale);
        JButton appointmentButton = new JButton(messages.getString("button.openAppointments"));
        view.getFrame().add(appointmentButton, java.awt.BorderLayout.SOUTH);

        // Add Customer
        view.getAddButton().addActionListener(e -> {
            Locale selectedLocale = view.getCurrentLocale();
            ResourceBundle msg = ResourceBundle.getBundle("resources.messages", selectedLocale);

            String name = JOptionPane.showInputDialog(msg.getString("prompt.enterName"));
            if (name == null)
                return;

            String phone = JOptionPane.showInputDialog(msg.getString("prompt.enterPhone"));
            if (phone == null)
                return;

            if (controller.addCustomer(name, phone)) {
                JOptionPane.showMessageDialog(null, msg.getString("message.customerAdded"));
            } else {
                JOptionPane.showMessageDialog(null, msg.getString("message.errorAddingCustomer"));
            }
        });

        // View Customers
        view.getViewButton().addActionListener(e -> {
            Locale selectedLocale = view.getCurrentLocale();
            ResourceBundle msg = ResourceBundle.getBundle("resources.messages", selectedLocale);

            var list = controller.getAllCustomers();
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(null, msg.getString("message.noCustomers"));
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (Customer c : list) {
                sb.append(c.getId()).append(" - ")
                        .append(c.getName())
                        .append(" | ").append(c.getPhone())
                        .append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());
        });

        // Open Appointment UI
        appointmentButton.addActionListener(e -> {
            Locale selectedLocale = view.getCurrentLocale();
            AppointmentUi ui = new AppointmentUi(selectedLocale);
            openUis.add(ui);
            ui.setVisible(true);
        });
    }
}
