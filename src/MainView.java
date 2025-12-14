import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import java.util.ResourceBundle;

public class MainView {

    private JFrame frame;
    private JButton btnAdd;
    private JButton btnView;
    private JComboBox<String> languageSelector;
    private ResourceBundle messages;
    private Locale currentLocale;

    public MainView() {
        // Default: English
        currentLocale = Locale.ENGLISH;
        messages = ResourceBundle.getBundle("resources.messages", currentLocale);

        frame = new JFrame(messages.getString("app.title"));
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Language selector
        languageSelector = new JComboBox<>(new String[] { "English", "Français" });
        languageSelector.addActionListener(e -> switchLanguage());

        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(languageSelector);
        frame.add(topPanel, BorderLayout.NORTH);

        // Buttons
        btnAdd = new JButton(messages.getString("button.addCustomer"));
        btnView = new JButton(messages.getString("button.viewCustomers"));

        JPanel panel = new JPanel();
        panel.add(btnAdd);
        panel.add(btnView);

        frame.add(panel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private void switchLanguage() {
        if (languageSelector.getSelectedIndex() == 0)
            currentLocale = Locale.ENGLISH;
        else
            currentLocale = Locale.FRENCH;

        messages = ResourceBundle.getBundle("resources.messages", currentLocale);
        frame.setTitle(messages.getString("app.title"));
        btnAdd.setText(messages.getString("button.addCustomer"));
        btnView.setText(messages.getString("button.viewCustomers"));
    }

    public Locale getCurrentLocale() {
        return currentLocale;
    }

    public JFrame getFrame() {
        return frame;
    }

    public JButton getAddButton() {
        return btnAdd;
    }

    public JButton getViewButton() {
        return btnView;
    }

}
