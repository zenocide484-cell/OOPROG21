import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ProjectTaskManagementGUI extends JFrame {

    // Class para mag-store sa information sa usa ka task
    static class Task {
        String title;
        String assignedTo;
        String priority;
        String dueDate;
        String status = "To Do"; // Default status sa task

        // Constructor para ma-set ang details sa task
        Task(String title, String assignedTo, String priority, String dueDate) {
            this.title = title;
            this.assignedTo = assignedTo;
            this.priority = priority;
            this.dueDate = dueDate;
        }
    }

    // Class para mag-store sa information sa project
    static class Project {
        String name;
        String description;

        // ArrayList para ma-store ang daghang tasks sa project
        ArrayList<Task> tasks = new ArrayList<Task>();

        // Constructor para ma-set ang project name ug description
        Project(String name, String description) {
            this.name = name;
            this.description = description;
        }

        // Method para maihap ang tasks base sa ilang status
        int count(String status) {
            int total = 0;

            // Mo-check sa matag task kung parehas ba ang status
            for (Task t : tasks) {
                if (t.status.equals(status)) {
                    total++;
                }
            }
            return total; // Ibalik ang total nga ihap
        }

        // Method para ma-compute ang percentage sa project progress
        int progress() {
            if (tasks.size() == 0) {
                return 0; 
            }
            return count("Done") * 100 / tasks.size();
        }

        // I-display ang project name ug iyang progress percentage
        public String toString() {
            return name + " (" + progress() + "%)";
        }
    }

    // Mag-store sa mga project nga makita sa project list
    DefaultListModel<Project> projectModel = new DefaultListModel<Project>();
    JList<Project> projectList = new JList<Project>(projectModel);

    // Variables para sa task table
    DefaultTableModel tableModel;
    JTable taskTable;

    // Text field para sa pag-search og task
    JTextField searchField = new JTextField(12);

    // Labels para sa project title ug task summary
    JLabel titleLabel = new JLabel("No project selected");
    JLabel summaryLabel = new JLabel(" ");

    // Progress bar para makita ang completion sa project
    JProgressBar progressBar = new JProgressBar(0, 100);

    // Mag-store sa mga tasks nga currently makita sa table
    // Para mahibaw-an nato kung unsa nga task ang napili nga row
    ArrayList<Task> shownTasks = new ArrayList<Task>();

    // Main constructor para himoon ang application window
    public ProjectTaskManagementGUI() {

        // I-set ang title ug size sa application window
        setTitle("Project and Task Management System");
        setSize(950, 550);

        // Mo-close ang program kung i-close ang window
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // I-center ang window sa screen
        setLocationRelativeTo(null);

        // Gamiton ang BorderLayout para ma-arrange ang components
        setLayout(new BorderLayout(10, 10));

        // Magbutang og space sa palibot sa application
        ((JComponent) getContentPane()).setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // I-add ang different panels sa application window
        add(makeTopPanel(), BorderLayout.NORTH);
        add(makeProjectPanel(), BorderLayout.WEST);
        add(makeTaskPanel(), BorderLayout.CENTER);
        add(makeBottomPanel(), BorderLayout.SOUTH);

        // I-refresh ang table sa pagsugod sa program
        refreshTable();
    }

    // Method para maghimo sa top panel nga naay title ug search buttons
    JPanel makeTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // I-display ang title sa system
        JLabel title = new JLabel("Project and Task Management System");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(title, BorderLayout.WEST);

        // Panel para sa search field ug buttons
        JPanel search = new JPanel();
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        search.add(searchField);
        search.add(searchButton);
        search.add(clearButton);

        panel.add(search, BorderLayout.EAST);

        // Kung i-click ang Search, i-refresh ang table base sa keyword
        searchButton.addActionListener(e -> refreshTable());

        // Kung i-click ang Clear, tangtangon ang search text
        // Dayon i-display balik ang tanang tasks
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
            return panel;
    }

    // Method para maghimo sa project panel sa left side
    JPanel makeProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // Butangan og title ang project panel
        panel.setBorder(BorderFactory.createTitledBorder("Projects"));
        panel.setPreferredSize(new Dimension(230, 0));

        // Kung mopili og project, i-refresh ang task table
        projectList.addListSelectionListener(e -> refreshTable());

        // I-display ang listahan sa mga project
        panel.add(new JScrollPane(projectList), BorderLayout.CENTER);

        
        JPanel buttons = new JPanel(new GridLayout(1, 2, 5, 5));
        JButton addButton = new JButton("Add");
        JButton deleteButton = new JButton("Delete");

        buttons.add(addButton);
        buttons.add(deleteButton);
        panel.add(buttons, BorderLayout.SOUTH);

        // I-connect ang buttons sa ilang corresponding methods
        addButton.addActionListener(e -> addProject());
        deleteButton.addActionListener(e -> deleteProject());

        return panel;
    }

    // Method para maghimo sa task panel
    JPanel makeTaskPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // Butangan og title ang task panel
        panel.setBorder(BorderFactory.createTitledBorder("Tasks"));

        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Mga column nga makita sa task table
        String[] columns = {"Title", "Assigned To", "Priority", "Due Date", "Status"};

        // DefaultTableModel para mag-manage sa data sa table
        tableModel = new DefaultTableModel(columns, 0) {

            // Dili pwede usbon directly ang data sulod sa table
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        // Maghimo og table gamit ang table model
        taskTable = new JTable(tableModel);

        // I-set ang height sa matag row
        taskTable.setRowHeight(24);

        // Pwede i-sort ang tasks pinaagi sa pag-click sa column header
        taskTable.setAutoCreateRowSorter(true);

        // Usa ra ka task ang pwede pilion at a time
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // I-display ang table sulod sa scroll pane
        panel.add(new JScrollPane(taskTable), BorderLayout.CENTER);

        return panel;
    }

    // Method para maghimo sa bottom panel
    JPanel makeBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Panel para sa task buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Add Task");
        JButton editButton = new JButton("Edit Task");
        JButton doneButton = new JButton("Mark Done");
        JButton deleteButton = new JButton("Delete Task");

        // I-add ang buttons sa panel
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(doneButton);
        buttons.add(deleteButton);

        panel.add(buttons, BorderLayout.WEST);

        // Panel para sa project progress ug task summary
        JPanel progress = new JPanel(new BorderLayout());

        // Ipakita ang percentage sulod sa progress bar
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(250, 22));

        progress.add(summaryLabel, BorderLayout.NORTH);
        progress.add(progressBar, BorderLayout.CENTER);

        panel.add(progress, BorderLayout.EAST);

        // I-connect ang matag button sa iyang method
        addButton.addActionListener(e -> addTask());
        editButton.addActionListener(e -> editTask());
        doneButton.addActionListener(e -> markDone());
        deleteButton.addActionListener(e -> deleteTask());

        return panel;
    }

    // Method para magdugang og bag-ong project
    void addProject() {

        // Text fields para sa project name ug description
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();

        // Form nga makita kung mag-add og project
        Object[] form = {"Project name:", nameField, "Description:", descField};

        // Magpakita og dialog box para mag-input sa project information
        int result = JOptionPane.showConfirmDialog(this, form, "Add Project", JOptionPane.OK_CANCEL_OPTION);

        // Kung i-cancel, dili ipadayon ang pag-add
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        // Dili pwede nga walay project name
        if (nameField.getText().trim().isEmpty()) {
            showError("Project name cannot be empty.");
            return;
        }

        // Maghimo og new project gamit ang gi-input nga information
        Project p = new Project(nameField.getText().trim(), descField.getText().trim());

        // I-add ang project sa project list
        projectModel.addElement(p);

        // Automatically pilion ang bag-ong project
        projectList.setSelectedValue(p, true);
    }

    // Method para mag-delete sa napili nga project
    void deleteProject() {

        // Kuhaon ang selected project
        Project p = projectList.getSelectedValue();

        // Kung walay napili nga project, magpakita og error
        if (p == null) {
            showError("Please select a project first.");
            return;
        }

        // Mangayo og confirmation before deleting the project
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + p.name + "\" and all its tasks?", "Confirm", JOptionPane.YES_NO_OPTION);

        // Kung YES ang gipili, i-delete ang project ug iyang tasks
        if (confirm == JOptionPane.YES_OPTION) {
            projectModel.removeElement(p);
            refreshTable();
        }
    }

    // Method para magdugang og bag-ong task
    void addTask() {

        // Kuhaon ang project nga napili
        Project p = projectList.getSelectedValue();

        // Kinahanglan naay selected project before mag-add og task
        if (p == null) {
            showError("Please select or add a project first.");
            return;
        }

        // Maghimo og new task nga naay default values
        Task t = new Task("", "", "Medium", "2026-12-31");

        // Ipakita ang task form ug i-save kung valid ang information
        if (showTaskForm(t, "Add Task")) {
            p.tasks.add(t);
            refreshTable();
        }
    }

    // Method para i-edit ang information sa selected task
    void editTask() {

        // Kuhaon ang selected task
        Task t = getSelectedTask();

        // Kung naa ang task ug na-save ang changes, i-refresh ang table
        if (t != null && showTaskForm(t, "Edit Task")) {
            refreshTable();
        }
    }

    // Method para usbon ang status sa task ngadto sa Done
    void markDone() {

    Task t = getSelectedTask();

    if (t != null) {

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to mark this task as Done?",
            "Confirm Task Completion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            t.status = "Done";
            refreshTable();

            JOptionPane.showMessageDialog(
                this,
                "Task successfully marked as Done!"
            );
        }
    }
}
    // Method para mag-delete sa selected task
    void deleteTask() {

        // Kuhaon ang selected task
        Task t = getSelectedTask();

        // Kung walay napili nga task, undangon ang method
        if (t == null) {
            return;
        }

        // Mangayo og confirmation before deleting
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete task \"" + t.title + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);

        // Kung YES ang gipili, tangtangon ang task sa project
        if (confirm == JOptionPane.YES_OPTION) {
            projectList.getSelectedValue().tasks.remove(t);
            refreshTable();
        }
    }

    // Method para magpakita sa form sa pag-add ug pag-edit sa task
    boolean showTaskForm(Task t, String heading) {

        // Mga text field para sa task information
        JTextField titleField = new JTextField(t.title);
        JTextField assignedField = new JTextField(t.assignedTo);

        // Dropdown para mopili sa priority
        JComboBox<String> priorityBox = new JComboBox<String>(
            new String[]{"Low", "Medium", "High"});

        JTextField dueField = new JTextField(t.dueDate);

        // Dropdown para mopili sa task status
        JComboBox<String> statusBox = new JComboBox<String>(
            new String[]{"To Do", "In Progress", "Done"});

        // I-display ang current priority ug status sa task
        priorityBox.setSelectedItem(t.priority);
        statusBox.setSelectedItem(t.status);

        // Form nga adunay tanang information sa task
        Object[] form = {
            "Title:", titleField,
            "Assigned to:", assignedField,
            "Priority:", priorityBox,
            "Due date (YYYY-MM-DD):", dueField,
            "Status:", statusBox
        };

        // Magpakita sa task form
        int result = JOptionPane.showConfirmDialog(this, form, heading, JOptionPane.OK_CANCEL_OPTION);

        // Kung Cancel ang gipili, dili i-save ang changes
        if (result != JOptionPane.OK_OPTION) {
            return false;
        }

        // Kuhaon ang due date ug tangtangon ang extra spaces
        String due = dueField.getText().trim();

        // I-check kung adunay sulod ang title ug assigned to
        if (titleField.getText().trim().isEmpty() || assignedField.getText().trim().isEmpty()) {
            showError("Please fill in the title and assigned to.");
            return false;
        }

        // I-check kung sakto ang format sa date
        if (!due.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showError("Date must look like 2026-12-31.");
            return false;
        }

        // I-save ang updated information sa task
        t.title = titleField.getText().trim();
        t.assignedTo = assignedField.getText().trim();
        t.priority = (String) priorityBox.getSelectedItem();
        t.dueDate = due;
        t.status = (String) statusBox.getSelectedItem();

        return true; // Nagpasabot nga successful ang pag-save
    }

    // Method para makuha ang task nga gipili sa table
    Task getSelectedTask() {

        // I-check kung naay napili nga project
        if (projectList.getSelectedValue() == null) {
            showError("Please select a project first.");
            return null;
        }

        // Kuhaon ang selected row sa task table
        int row = taskTable.getSelectedRow();

        // Kung walay napili nga row, magpakita og error
        if (row == -1) {
            showError("Please select a task in the table first.");
            return null;
        }

        // I-convert ang row index kung gi-sort ang table
        int modelRow = taskTable.convertRowIndexToModel(row);

        // Ibalik ang task nga katumbas sa selected row
        return shownTasks.get(modelRow);
    }

    // Method para i-refresh ug i-update ang task table
    void refreshTable() {

        // Tangtangon ang old rows sa table
        tableModel.setRowCount(0);

        // I-clear ang listahan sa displayed tasks
        shownTasks.clear();

        // I-refresh ang project list display
        projectList.repaint();

        // Kuhaon ang selected project
        Project p = projectList.getSelectedValue();

        // Kung walay selected project
        if (p == null) {
            titleLabel.setText("No project selected");
            summaryLabel.setText(" ");
            progressBar.setValue(0);
            progressBar.setString("0%");
            return;
        }

        // I-display ang project name ug description
        titleLabel.setText(p.name + "  -  " + p.description);

        // Kuhaon ang keyword nga gi-input sa search field
        // Himoon nga lowercase para dili sensitive sa capital letters
        String keyword = searchField.getText().trim().toLowerCase();

        // I-check ang matag task sulod sa selected project
        for (Task t : p.tasks) {

            // I-display ang task kung walay search keyword
            // O kung ang task title adunay matching keyword
            if (keyword.isEmpty() ||
    t.title.toLowerCase().contains(keyword) ||
    t.assignedTo.toLowerCase().contains(keyword)) {

                // I-add ang task sa displayed task list
                shownTasks.add(t);

                // I-add ang task information sa table
                tableModel.addRow(new Object[]{
                    t.title, t.assignedTo, t.priority, t.dueDate, t.status
                });
            }
        }

        // I-display ang total number sa tasks base sa ilang status
        summaryLabel.setText("To Do: " + p.count("To Do")
                + "  |  In Progress: " + p.count("In Progress")
                + "  |  Done: " + p.count("Done"));

        // I-update ang progress bar base sa project completion
        progressBar.setValue(p.progress());

        // I-display ang completion percentage
        progressBar.setString(p.progress() + "% Complete");
    }

    // Method para magpakita og error message kung naay problema
    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Main method: mao ni ang starting point sa program
    public static void main(String[] args) {

        try {
            // Gamiton ang appearance sa current operating system
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

        } catch (Exception e) {
            // Kung naay error, gamiton ang default appearance sa Java
        }

        // Mo-run ang GUI program sa Event Dispatch Thread
        SwingUtilities.invokeLater(() ->
            new ProjectTaskManagementGUI().setVisible(true));
    }
}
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
