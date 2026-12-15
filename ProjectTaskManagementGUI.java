import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ProjectTaskManagementGUI extends JFrame {

    static class Task {
        String title;
        String assignedTo;
        String priority;
        String dueDate;
        String status = "To Do";

        Task(String title, String assignedTo, String priority, String dueDate) {
            this.title = title;
            this.assignedTo = assignedTo;
            this.priority = priority;
            this.dueDate = dueDate;
        }
    }

    static class Project {
        String name;
        String description;
        ArrayList<Task> tasks = new ArrayList<Task>();

        Project(String name, String description) {
            this.name = name;
            this.description = description;
        }

        int count(String status) {
            int total = 0;
            for (Task t : tasks) {
                if (t.status.equals(status)) {
                    total++;
                }
            }
            return total;
        }

        int progress() {
            if (tasks.size() == 0) {
                return 0;
            }
            return count("Done") * 100 / tasks.size();
        }

        public String toString() {
            return name + " (" + progress() + "%)";
        }
    }

    DefaultListModel<Project> projectModel = new DefaultListModel<Project>();
    JList<Project> projectList = new JList<Project>(projectModel);
    DefaultTableModel tableModel;
    JTable taskTable;
    JTextField searchField = new JTextField(12);
    JLabel titleLabel = new JLabel("No project selected");
    JLabel summaryLabel = new JLabel(" ");
    JProgressBar progressBar = new JProgressBar(0, 100);

    // Tasks currently shown in the table (so we know which row is which task)
    ArrayList<Task> shownTasks = new ArrayList<Task>();

    public ProjectTaskManagementGUI() {
        setTitle("Project and Task Management System");
        setSize(950, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(makeTopPanel(), BorderLayout.NORTH);
        add(makeProjectPanel(), BorderLayout.WEST);
        add(makeTaskPanel(), BorderLayout.CENTER);
        add(makeBottomPanel(), BorderLayout.SOUTH);

        refreshTable();
    }

    JPanel makeTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Project and Task Management System");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(title, BorderLayout.WEST);

        JPanel search = new JPanel();
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        search.add(searchField);
        search.add(searchButton);
        search.add(clearButton);
        panel.add(search, BorderLayout.EAST);

        searchButton.addActionListener(e -> refreshTable());
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
        return panel;
    }

    JPanel makeProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Projects"));
        panel.setPreferredSize(new Dimension(230, 0));

        projectList.addListSelectionListener(e -> refreshTable());
        panel.add(new JScrollPane(projectList), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 5, 5));
        JButton addButton = new JButton("Add");
        JButton deleteButton = new JButton("Delete");
        buttons.add(addButton);
        buttons.add(deleteButton);
        panel.add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addProject());
        deleteButton.addActionListener(e -> deleteProject());
        return panel;
    }

    JPanel makeTaskPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Tasks"));

        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Title", "Assigned To", "Priority", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(24);
        taskTable.setAutoCreateRowSorter(true); // click a column header to sort
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(taskTable), BorderLayout.CENTER);
        return panel;
    }

    JPanel makeBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Task");
        JButton editButton = new JButton("Edit Task");
        JButton doneButton = new JButton("Mark Done");
        JButton deleteButton = new JButton("Delete Task");
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(doneButton);
        buttons.add(deleteButton);
        panel.add(buttons, BorderLayout.WEST);

        JPanel progress = new JPanel(new BorderLayout());
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(250, 22));
        progress.add(summaryLabel, BorderLayout.NORTH);
        progress.add(progressBar, BorderLayout.CENTER);
        panel.add(progress, BorderLayout.EAST);

        addButton.addActionListener(e -> addTask());
        editButton.addActionListener(e -> editTask());
        doneButton.addActionListener(e -> markDone());
        deleteButton.addActionListener(e -> deleteTask());
        return panel;
    }

    void addProject() {
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        Object[] form = {"Project name:", nameField, "Description:", descField};

        int result = JOptionPane.showConfirmDialog(this, form, "Add Project", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        if (nameField.getText().trim().isEmpty()) {
            showError("Project name cannot be empty.");
            return;
        }
        Project p = new Project(nameField.getText().trim(), descField.getText().trim());
        projectModel.addElement(p);
        projectList.setSelectedValue(p, true);
    }

    void deleteProject() {
        Project p = projectList.getSelectedValue();
        if (p == null) {
            showError("Please select a project first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + p.name + "\" and all its tasks?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            projectModel.removeElement(p);
            refreshTable();
        }
    }

    void addTask() {
        Project p = projectList.getSelectedValue();
        if (p == null) {
            showError("Please select or add a project first.");
            return;
        }
        Task t = new Task("", "", "Medium", "2026-12-31");
        if (showTaskForm(t, "Add Task")) {
            p.tasks.add(t);
            refreshTable();
        }
    }

    void editTask() {
        Task t = getSelectedTask();
        if (t != null && showTaskForm(t, "Edit Task")) {
            refreshTable();
        }
    }

    void markDone() {
        Task t = getSelectedTask();
        if (t != null) {
            t.status = "Done";
            refreshTable();
        }
    }

    void deleteTask() {
        Task t = getSelectedTask();
        if (t == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete task \"" + t.title + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            projectList.getSelectedValue().tasks.remove(t);
            refreshTable();
        }
    }

    boolean showTaskForm(Task t, String heading) {
        JTextField titleField = new JTextField(t.title);
        JTextField assignedField = new JTextField(t.assignedTo);
        JComboBox<String> priorityBox = new JComboBox<String>(new String[]{"Low", "Medium", "High"});
        JTextField dueField = new JTextField(t.dueDate);
        JComboBox<String> statusBox = new JComboBox<String>(new String[]{"To Do", "In Progress", "Done"});
        priorityBox.setSelectedItem(t.priority);
        statusBox.setSelectedItem(t.status);

        Object[] form = {
            "Title:", titleField,
            "Assigned to:", assignedField,
            "Priority:", priorityBox,
            "Due date (YYYY-MM-DD):", dueField,
            "Status:", statusBox
        };

        int result = JOptionPane.showConfirmDialog(this, form, heading, JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return false;
        }

        String due = dueField.getText().trim();
        if (titleField.getText().trim().isEmpty() || assignedField.getText().trim().isEmpty()) {
            showError("Please fill in the title and assigned to.");
            return false;
        }
        if (!due.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showError("Date must look like 2026-12-31.");
            return false;
        }

        t.title = titleField.getText().trim();
        t.assignedTo = assignedField.getText().trim();
        t.priority = (String) priorityBox.getSelectedItem();
        t.dueDate = due;
        t.status = (String) statusBox.getSelectedItem();
        return true;
    }

    Task getSelectedTask() {
        if (projectList.getSelectedValue() == null) {
            showError("Please select a project first.");
            return null;
        }
        int row = taskTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a task in the table first.");
            return null;
        }
        // convert the row in case the table is sorted
        int modelRow = taskTable.convertRowIndexToModel(row);
        return shownTasks.get(modelRow);
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        shownTasks.clear();
        projectList.repaint();

        Project p = projectList.getSelectedValue();
        if (p == null) {
            titleLabel.setText("No project selected");
            summaryLabel.setText(" ");
            progressBar.setValue(0);
            progressBar.setString("0%");
            return;
        }

        titleLabel.setText(p.name + "  -  " + p.description);
        String keyword = searchField.getText().trim().toLowerCase();

        for (Task t : p.tasks) {
            if (keyword.isEmpty() || t.title.toLowerCase().contains(keyword)) {
                shownTasks.add(t);
                tableModel.addRow(new Object[]{t.title, t.assignedTo, t.priority, t.dueDate, t.status});
            }
        }

        summaryLabel.setText("To Do: " + p.count("To Do")
                + "  |  In Progress: " + p.count("In Progress")
                + "  |  Done: " + p.count("Done"));
        progressBar.setValue(p.progress());
        progressBar.setString(p.progress() + "% Complete");
    }

    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // use the default look if this fails
        }
        SwingUtilities.invokeLater(() -> new ProjectTaskManagementGUI().setVisible(true));
    }
}
