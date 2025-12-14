import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class AppointmentUi extends JFrame implements AppointmentObserver {

    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> statusFilter;
    private ResourceBundle messages;
    private Locale currentLocale = Locale.ENGLISH;

    public AppointmentUi(Locale locale) {
        this.currentLocale = locale;
        messages = ResourceBundle.getBundle("resources.messages", currentLocale);

        setTitle(messages.getString("appointments.title"));
        setSize(850, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        AppointmentManager.getInstance().addObserver(this);

        // Top panel (filter)
        JPanel topPanel = new JPanel(new FlowLayout());
        statusFilter = new JComboBox<>(new String[] {
                messages.getString("combo.all"),
                messages.getString("status.pending"),
                messages.getString("status.confirmed"),
                messages.getString("status.completed"),
                messages.getString("status.cancelled")
        });
        topPanel.add(new JLabel(messages.getString("label.status")));
        topPanel.add(statusFilter);

        JButton filterButton = new JButton(messages.getString("button.filter"));
        filterButton.addActionListener(e -> refreshTable());
        topPanel.add(filterButton);

        add(topPanel, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new Object[] {
                "ID",
                messages.getString("label.customer"),
                messages.getString("label.employee"),
                messages.getString("label.service"),
                messages.getString("label.date"),
                messages.getString("label.time"),
                messages.getString("label.status")
        }, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom buttons
        JPanel bottom = new JPanel(new FlowLayout());
        JButton addButton = new JButton(messages.getString("button.addAppointment"));
        JButton updateButton = new JButton(messages.getString("button.updateStatus"));
        bottom.add(addButton);
        bottom.add(updateButton);
        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(e -> openAddDialog());
        updateButton.addActionListener(e -> updateStatus());

        refreshTable();
    }

    private void openAddDialog() {
        JTextField customerField = new JTextField();
        JComboBox<String> employeeBox = new JComboBox<>(new String[] { "1 - John", "2 - Sarah" });
        JComboBox<String> serviceBox = new JComboBox<>(new String[] { "1 - Oil Change", "2 - Tire Rotation" });
        JTextField dateField = new JTextField();
        JTextField timeField = new JTextField();
        JComboBox<String> statusBox = new JComboBox<>(new String[] {
                messages.getString("status.pending"),
                messages.getString("status.confirmed"),
                messages.getString("status.completed"),
                messages.getString("status.cancelled")
        });
        statusBox.setSelectedItem(messages.getString("status.pending"));

        Object[] fields = {
                messages.getString("label.customer"), customerField,
                messages.getString("label.employee"), employeeBox,
                messages.getString("label.service"), serviceBox,
                messages.getString("label.date"), dateField,
                messages.getString("label.time"), timeField,
                messages.getString("label.status"), statusBox
        };

        int result = JOptionPane.showConfirmDialog(this, fields,
                messages.getString("button.addAppointment"), JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            if (customerField.getText().trim().isEmpty() ||
                    dateField.getText().trim().isEmpty() ||
                    timeField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, messages.getString("validation.missingFields"));
                return;
            }

            Appointment a = new Appointment(
                    (int) (Math.random() * 1000),
                    Integer.parseInt(employeeBox.getSelectedItem().toString().split(" - ")[0]),
                    Integer.parseInt(serviceBox.getSelectedItem().toString().split(" - ")[0]),
                    dateField.getText(),
                    timeField.getText(),
                    (String) statusBox.getSelectedItem());
            AppointmentManager.getInstance().addAppointment(a);
        }
    }

    public void updateLanguage(Locale locale) {
        this.currentLocale = locale;
        messages = ResourceBundle.getBundle("resources.messages", currentLocale);

        setTitle(messages.getString("appointments.title"));
        // Update every visible text element
        ((JLabel) ((JPanel) getContentPane().getComponent(0)).getComponent(0))
                .setText(messages.getString("label.status"));
        // easiest for a demo: rebuild the whole UI
        getContentPane().removeAll();
        new AppointmentUi(locale); // rebuild with new locale
        revalidate();
        repaint();
    }

    private void updateStatus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, messages.getString("validation.selectAppointment"));
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String[] statuses = {
                messages.getString("status.pending"),
                messages.getString("status.confirmed"),
                messages.getString("status.completed"),
                messages.getString("status.cancelled")
        };

        String newStatus = (String) JOptionPane.showInputDialog(
                this,
                messages.getString("label.status"),
                messages.getString("button.updateStatus"),
                JOptionPane.PLAIN_MESSAGE,
                null,
                statuses,
                statuses[0]);

        if (newStatus != null) {
            AppointmentManager.getInstance().updateStatus(id, newStatus);
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        String selectedStatus = (String) statusFilter.getSelectedItem();
        List<Appointment> list = AppointmentManager.getInstance().filterByStatus(selectedStatus);
        for (Appointment a : list) {
            model.addRow(new Object[] {
                    a.getId(),
                    a.getCustomerId(),
                    a.getEmployeeId(),
                    a.getServiceId(),
                    a.getDate(),
                    a.getTime(),
                    a.getStatus()
            });
        }
    }

    @Override
    public void onAppointmentListChanged() {
        refreshTable();
    }
}