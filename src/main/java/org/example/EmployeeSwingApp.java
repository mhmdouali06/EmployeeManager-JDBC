package org.example;



import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeSwingApp extends JFrame {

    private final EmployeeDAO employeeDAO;

    // Batch tab
    private JTextField nameField;
    private JTextField deptField;
    private JTextField salaryField;
    private DefaultListModel<Employee> batchListModel;

    // Salary tab
    private JTextField deptBonusField;
    private JTextField bonusField;

    // Pagination tab
    private JTextField pageField;
    private JTextField sizeField;
    private EmployeeTableModel employeeTableModel;

    // Status bar
    private JLabel statusLabel;

    public EmployeeSwingApp() {
        // Look & Feel système
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        DBConnection db = new DBConnection();
        employeeDAO = new EmployeeDAO(db);

        setTitle("Gestion des employés");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainTabs(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
    }

    private JComponent createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        header.setBackground(new Color(33, 150, 243));

        JLabel title = new JLabel("Gestion des employés JDBC", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JComponent createMainTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Ajouter (Batch)", createBatchTab());
        tabs.addTab("Augmenter salaires", createSalaryTab());
        tabs.addTab("Liste paginée", createPaginationTab());
        return tabs;
    }

    private JComponent createStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        statusLabel = new JLabel("Prêt.");
        panel.add(statusLabel, BorderLayout.WEST);
        return panel;
    }

    // ========== TAB 1 : BATCH INSERT ==========

    private JComponent createBatchTab() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left: form
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createTitledBorder("Ajouter un employé au batch"));

        nameField = new JTextField(15);
        deptField = new JTextField(15);
        salaryField = new JTextField(15);

        formCard.add(createLabeledField("Nom complet :", nameField));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(createLabeledField("Département :", deptField));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(createLabeledField("Salaire :", salaryField));
        formCard.add(Box.createVerticalStrut(12));

        JButton addToBatchBtn = new JButton("Ajouter au batch");
        addToBatchBtn.addActionListener(e -> addEmployeeToBatch());
        formCard.add(addToBatchBtn);

        // Right: batch list
        JPanel listCard = new JPanel(new BorderLayout());
        listCard.setBorder(BorderFactory.createTitledBorder("Employés dans le batch"));

        batchListModel = new DefaultListModel<>();
        JList<Employee> batchList = new JList<>(batchListModel);
        batchList.setVisibleRowCount(8);
        JScrollPane scroll = new JScrollPane(batchList);
        listCard.add(scroll, BorderLayout.CENTER);

        JButton sendBatchBtn = new JButton("Enregistrer le batch en base");
        sendBatchBtn.addActionListener(e -> sendBatchToDatabase());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(sendBatchBtn);
        listCard.add(btnPanel, BorderLayout.SOUTH);

        // Put both in a split pane
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, listCard);
        split.setResizeWeight(0.4);

        root.add(split, BorderLayout.CENTER);
        return root;
    }

    private JPanel createLabeledField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel jLabel = new JLabel(label);
        panel.add(jLabel, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void addEmployeeToBatch() {
        String name = nameField.getText().trim();
        String dept = deptField.getText().trim();
        String salaryText = salaryField.getText().trim();

        if (name.isEmpty() || dept.isEmpty() || salaryText.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        try {
            double salary = Double.parseDouble(salaryText);
            Employee e = new Employee(0, name, dept, salary);
            batchListModel.addElement(e);

            nameField.setText("");
            deptField.setText("");
            salaryField.setText("");

            showInfo("Employé ajouté au batch.");
        } catch (NumberFormatException ex) {
            showError("Salaire invalide.");
        }
    }

    private void sendBatchToDatabase() {
        if (batchListModel.isEmpty()) {
            showInfo("Aucun employé dans le batch.");
            return;
        }

        List<Employee> employees = new ArrayList<>();
        for (int i = 0; i < batchListModel.size(); i++) {
            employees.add(batchListModel.get(i));
        }

        employeeDAO.insertBatch(employees);
        batchListModel.clear();
        showInfo("Batch enregistré : " + employees.size() + " employés.");
    }

    // ========== TAB 2 : INCREASE SALARY ==========

    private JComponent createSalaryTab() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(20, 200, 20, 200));

        JLabel info = new JLabel("Augmenter le salaire de tous les employés d'un département");
        info.setAlignmentX(Component.CENTER_ALIGNMENT);
        info.setFont(info.getFont().deriveFont(Font.PLAIN, 14f));

        deptBonusField = new JTextField(15);
        bonusField = new JTextField(15);

        JPanel deptPanel = createLabeledField("Département :", deptBonusField);
        JPanel bonusPanel = createLabeledField("Bonus (montant) :", bonusField);

        JButton increaseBtn = new JButton("Appliquer l'augmentation");
        increaseBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        increaseBtn.addActionListener(e -> increaseSalaryByDept());

        root.add(info);
        root.add(Box.createVerticalStrut(15));
        root.add(deptPanel);
        root.add(Box.createVerticalStrut(10));
        root.add(bonusPanel);
        root.add(Box.createVerticalStrut(20));
        root.add(increaseBtn);

        return root;
    }

    private void increaseSalaryByDept() {
        String dept = deptBonusField.getText().trim();
        String bonusText = bonusField.getText().trim();

        if (dept.isEmpty() || bonusText.isEmpty()) {
            showError("Veuillez remplir département et bonus.");
            return;
        }

        try {
            double bonus = Double.parseDouble(bonusText);
            employeeDAO.increaseSalaryByDepartment(dept, bonus);
            showInfo("Bonus de " + bonus + " appliqué au département " + dept + ".");
        } catch (NumberFormatException ex) {
            showError("Bonus invalide.");
        }
    }

    // ========== TAB 3 : PAGINATION ==========

    private JComponent createPaginationTab() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pageField = new JTextField("1", 4);
        sizeField = new JTextField("5", 4);
        JButton loadBtn = new JButton("Charger");

        loadBtn.addActionListener(e -> loadPage());

        top.add(new JLabel("Page :"));
        top.add(pageField);
        top.add(Box.createHorizontalStrut(10));
        top.add(new JLabel("Taille :"));
        top.add(sizeField);
        top.add(Box.createHorizontalStrut(10));
        top.add(loadBtn);

        root.add(top, BorderLayout.NORTH);

        employeeTableModel = new EmployeeTableModel();
        JTable table = new JTable(employeeTableModel);
        table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table);

        root.add(scroll, BorderLayout.CENTER);

        return root;
    }

    private void loadPage() {
        try {
            int page = Integer.parseInt(pageField.getText().trim());
            int size = Integer.parseInt(sizeField.getText().trim());

            List<Employee> employees = employeeDAO.findPage(page, size);
            employeeTableModel.setEmployees(employees);

            showInfo("Page " + page + " chargée (" + employees.size() + " employés).");
        } catch (NumberFormatException ex) {
            showError("Page et taille doivent être des nombres valides.");
        }
    }

    // ========== STATUS & MESSAGES ==========

    private void showInfo(String msg) {
        statusLabel.setText(msg);
    }

    private void showError(String msg) {
        statusLabel.setText(msg);
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    // ========== TABLE MODEL ==========

    private static class EmployeeTableModel extends AbstractTableModel {

        private final String[] columns = {"ID", "Nom", "Département", "Salaire"};
        private List<Employee> employees = new ArrayList<>();

        public void setEmployees(List<Employee> employees) {
            this.employees = employees != null ? employees : new ArrayList<>();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return employees.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Employee e = employees.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> e.getId();
                case 1 -> e.getName();
                case 2 -> e.getDepartment();
                case 3 -> e.getSalary();
                default -> null;
            };
        }
    }

    // ========== MAIN ==========

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EmployeeSwingApp app = new EmployeeSwingApp();
            app.setVisible(true);
        });
    }
}
