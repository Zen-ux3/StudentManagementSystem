package com.mycompany.studentmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class StudentManagementSystem extends JFrame implements ActionListener {
    private final JLabel studentIdLabel, firstNameLabel, lastNameLabel, majorLabel, phoneLabel, gpaLabel, dobLabel;
    private final JTextField studentIdField, firstNameField, lastNameField, majorField, phoneField, gpaField, dobField;
    private final JButton addButton, displayButton, sortButton, searchButton, modifyButton, deleteButton;
    private Connection conn;
    private Statement stmt;

    // Database configuration
    private static final String DB_URL = "jdbc:mysql://localhost:3306/studentmanagementsystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "582590"; // Change if your MySQL has no password use: ""

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new StudentManagementSystem();
        });
    }

    public StudentManagementSystem() {
        setTitle("Student Management System");
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Initialize labels
        studentIdLabel = new JLabel("Student ID *:");
        firstNameLabel = new JLabel("First Name *:");
        lastNameLabel = new JLabel("Last Name *:");
        majorLabel = new JLabel("Major:");
        phoneLabel = new JLabel("Phone:");
        gpaLabel = new JLabel("GPA (0.0-4.0):");
        dobLabel = new JLabel("Date of Birth (yyyy-mm-dd):");

        // Initialize text fields
        studentIdField = new JTextField(20);
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        majorField = new JTextField(20);
        phoneField = new JTextField(20);
        gpaField = new JTextField(20);
        dobField = new JTextField(20);
        
        // Add tooltips
        dobField.setToolTipText("Format: yyyy-mm-dd (e.g., 2000-01-15)");
        gpaField.setToolTipText("Enter GPA between 0.0 and 4.0");

        // Initialize buttons
        addButton = new JButton("Add Student");
        displayButton = new JButton("Display All");
        sortButton = new JButton("Sort");
        searchButton = new JButton("Search");
        modifyButton = new JButton("Modify");
        deleteButton = new JButton("Delete");

        // Add components to panel
        int row = 0;
        
        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(studentIdLabel, gbc);
        gbc.gridx = 1;
        panel.add(studentIdField, gbc);

        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(firstNameLabel, gbc);
        gbc.gridx = 1;
        panel.add(firstNameField, gbc);

        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(lastNameLabel, gbc);
        gbc.gridx = 1;
        panel.add(lastNameField, gbc);

        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(majorLabel, gbc);
        gbc.gridx = 1;
        panel.add(majorField, gbc);

        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(phoneLabel, gbc);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);

        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(gpaLabel, gbc);
        gbc.gridx = 1;
        panel.add(gpaField, gbc);

        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(dobLabel, gbc);
        gbc.gridx = 1;
        panel.add(dobField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(addButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(sortButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(modifyButton);
        buttonPanel.add(deleteButton);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        // action listeners
        addButton.addActionListener(this);
        displayButton.addActionListener(this);
        sortButton.addActionListener(this);
        searchButton.addActionListener(this);
        modifyButton.addActionListener(this);
        deleteButton.addActionListener(this);

        // panel to frame
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        //Initialize database connection BEFORE showing window
        if (initializeDatabase()) {
            setVisible(true);
        } else {
            JOptionPane.showMessageDialog(null, 
                "Failed to connect to database. Application will exit.",
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    // Database initialization method
    private boolean initializeDatabase() {
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            //Add connection parameters to fix common issues
            String connectionURL = DB_URL + 
                "?useSSL=false" +
                "&allowPublicKeyRetrieval=true" +
                "&serverTimezone=UTC" +
                "&autoReconnect=true";
            
            System.out.println("Connecting to: " + connectionURL);
            System.out.println("Username: " + DB_USER);
            
            // Establish connection
            conn = DriverManager.getConnection(connectionURL, DB_USER, DB_PASSWORD);
            stmt = conn.createStatement();
            
            // Create table if not exists
            createTableIfNeeded();
            
            System.out.println(" Database connected successfully!");
            return true;
            
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, """
                                                 MySQL JDBC Driver not found.
                                                Please add mysql-connector-java.jar to your project.
                                                Download from: https://dev.mysql.com/downloads/connector/j/""",
                "Driver Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                """
                 Cannot connect to database.
                
                Error: """ + e.getMessage() + "\n\n" +
                "? Please check:\n" +
                "1. MySQL service is running\n" +
                "2. Database 'studentmanagementsystem' exists\n" +
                "3. Username: " + DB_USER + "\n" +
                "4. Password is correct\n\n" +
                " Quick fixes:\n" +
                "- Open MySQL Workbench and run:\n" +
                "  CREATE DATABASE studentmanagementsystem;\n" +
                "- If no password, set DB_PASSWORD = \"\"",
                "Database Connection Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void createTableIfNeeded() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS students (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "student_id VARCHAR(20) UNIQUE NOT NULL, " +
                    "first_name VARCHAR(50) NOT NULL, " +
                    "last_name VARCHAR(50) NOT NULL, " +
                    "major VARCHAR(50), " +
                    "phone VARCHAR(20), " +
                    "gpa DECIMAL(3,2), " +
                    "date_of_birth DATE, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
        stmt.execute(sql);
        System.out.println(" Table 'students' created or already exists");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == addButton) {
                addStudentToDatabase();
            } else if (e.getSource() == displayButton) {
                displayAllStudents();
            } else if (e.getSource() == sortButton) {
                sortStudents();
            } else if (e.getSource() == searchButton) {
                searchStudents();
            } else if (e.getSource() == modifyButton) {
                modifyStudent();
            } else if (e.getSource() == deleteButton) {
                deleteStudent();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Database error: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // This method stores data in MySQL
    private void addStudentToDatabase() throws SQLException {
        // Get values from form
        String studentId = studentIdField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String major = majorField.getText().trim();
        String phone = phoneField.getText().trim();
        String gpaText = gpaField.getText().trim();
        String dobText = dobField.getText().trim();

        // Validate required fields
        if (studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID is required!", "Error", JOptionPane.ERROR_MESSAGE);
            studentIdField.requestFocus();
            return;
        }
        if (firstName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "First Name is required!", "Error", JOptionPane.ERROR_MESSAGE);
            firstNameField.requestFocus();
            return;
        }
        if (lastName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Last Name is required!", "Error", JOptionPane.ERROR_MESSAGE);
            lastNameField.requestFocus();
            return;
        }

        // Check if student ID already exists
        if (studentExists(studentId)) {
            JOptionPane.showMessageDialog(this, 
                "Student ID " + studentId + " already exists!", 
                "Duplicate Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ✅ SQL INSERT statement - This stores data in MySQL
        String sql = "INSERT INTO students (student_id, first_name, last_name, major, phone, gpa, date_of_birth) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            pstmt.setString(2, firstName);
            pstmt.setString(3, lastName);
            
            // Handle optional fields
            if (!major.isEmpty()) {
                pstmt.setString(4, major);
            } else {
                pstmt.setNull(4, Types.VARCHAR);
            }
            
            if (!phone.isEmpty()) {
                pstmt.setString(5, phone);
            } else {
                pstmt.setNull(5, Types.VARCHAR);
            }
            
            // Handle GPA
            if (!gpaText.isEmpty()) {
                try {
                    double gpa = Double.parseDouble(gpaText);
                    if (gpa < 0.0 || gpa > 4.0) {
                        JOptionPane.showMessageDialog(this, 
                            "GPA must be between 0.0 and 4.0!", 
                            "Validation Error", 
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    pstmt.setDouble(6, gpa);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, 
                        "Invalid GPA format! Please enter a number.", 
                        "Validation Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                pstmt.setNull(6, Types.DECIMAL);
            }
            
            // Handle Date of Birth
            if (!dobText.isEmpty()) {
                if (isValidDate(dobText)) {
                    try {
                        java.sql.Date dob = java.sql.Date.valueOf(dobText);
                        pstmt.setDate(7, dob);
                    } catch (IllegalArgumentException e) {
                        JOptionPane.showMessageDialog(this, 
                            "Invalid date! Please use yyyy-mm-dd format.", 
                            "Validation Error", 
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Invalid date format! Please use yyyy-mm-dd.", 
                        "Validation Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                pstmt.setNull(7, Types.DATE);
            }
            
            //  Execute INSERT - This sends data to MySQL
            int rowsInserted = pstmt.executeUpdate();
            
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, 
                    """
                     Student added successfully!
                    Student ID: """ + studentId + "\n" +
                    "Name: " + firstName + " " + lastName + "\n\n" +
                    " Data is now stored in MySQL database!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Clear form
                clearForm();
                
                //  Verify data was stored
                verifyDataInMySQL(studentId);
            }
        }
    }

    //  Method to verify data was stored in MySQL
    private void verifyDataInMySQL(String studentId) {
        try {
            String sql = "SELECT * FROM students WHERE student_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("✅ Verified - Data stored in MySQL:");
                System.out.println("   Student ID: " + rs.getString("student_id"));
                System.out.println("   Name: " + rs.getString("first_name") + " " + rs.getString("last_name"));
                System.out.println("   Major: " + rs.getString("major"));
                System.out.println("   Stored at: " + rs.getTimestamp("created_at"));
            }
        } catch (SQLException e) {
            System.out.println("⚠️ Could not verify data: " + e.getMessage());
        }
    }

    private boolean studentExists(String studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE student_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    private boolean isValidDate(String dateStr) {
        return dateStr.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    //  This method retrieves data FROM MySQL
    private void displayAllStudents() throws SQLException {
        String sql = "SELECT * FROM students ORDER BY last_name, first_name";
        ResultSet rs = stmt.executeQuery(sql);
        
        // Display in table
        displayResultsInTable(rs, "All Students");
        
        //  Also print to console for debugging
        printToConsole(rs);
    }

    //  Helper to print data to console
    private void printToConsole(ResultSet rs) throws SQLException {
        System.out.println("\n Data retrieved from MySQL:");
        System.out.println("ID | Student ID | First Name | Last Name | Major | Phone | GPA | Date of Birth");
        System.out.println("-------------------------------------------------------------------------------");
        
        // Reset cursor
        rs.beforeFirst();
        while (rs.next()) {
            System.out.printf("%-3d| %-11s| %-11s| %-10s| %-7s| %-10s| %-4.2f| %s\n",
                rs.getInt("id"),
                rs.getString("student_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("major") != null ? rs.getString("major") : "N/A",
                rs.getString("phone") != null ? rs.getString("phone") : "N/A",
                rs.getDouble("gpa"),
                rs.getDate("date_of_birth") != null ? rs.getDate("date_of_birth") : "N/A"
            );
        }
    }

    private void sortStudents() throws SQLException {
        String[] options = {"First Name", "Last Name", "Major", "GPA (High to Low)", "Date of Birth"};
        String choice = (String) JOptionPane.showInputDialog(this, 
            "Sort by:", "Sort", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        
        if (choice == null) return;
        
        String sql = "SELECT * FROM students ORDER BY ";
        switch (choice) {
            case "First Name" -> sql += "first_name";
            case "Last Name" -> sql += "last_name";
            case "Major" -> sql += "major";
            case "GPA (High to Low)" -> sql += "gpa DESC";
            case "Date of Birth" -> sql += "date_of_birth";
        }
        
        ResultSet rs = stmt.executeQuery(sql);
        displayResultsInTable(rs, "Sorted by " + choice);
    }

    private void searchStudents() throws SQLException {
        String[] options = {"Student ID", "Last Name", "Major"};
        String choice = (String) JOptionPane.showInputDialog(this, 
            "Search by:", "Search", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        
        if (choice == null) return;
        
        String column = "";
        switch (choice) {
            case "Student ID" -> column = "student_id";
            case "Last Name" -> column = "last_name";
            case "Major" -> column = "major";
        }
        
        String searchTerm = JOptionPane.showInputDialog(this, 
            "Enter " + choice.toLowerCase() + " to search:");
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) return;
        
        String sql = "SELECT * FROM students WHERE " + column + " LIKE ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + searchTerm.trim() + "%");
            ResultSet rs = pstmt.executeQuery();
            displayResultsInTable(rs, "Search Results for " + choice + ": " + searchTerm);
        }
    }

    private void modifyStudent() throws SQLException {
        String studentId = JOptionPane.showInputDialog(this, "Enter Student ID to modify:");
        if (studentId == null || studentId.trim().isEmpty()) return;
        
        if (!studentExists(studentId)) {
            JOptionPane.showMessageDialog(this, "Student not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get current student data FROM MySQL
        String sql = "SELECT * FROM students WHERE student_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // Pre-fill form with current data
                studentIdField.setText(rs.getString("student_id"));
                firstNameField.setText(rs.getString("first_name"));
                lastNameField.setText(rs.getString("last_name"));
                majorField.setText(rs.getString("major") != null ? rs.getString("major") : "");
                phoneField.setText(rs.getString("phone") != null ? rs.getString("phone") : "");
                
                double gpa = rs.getDouble("gpa");
                gpaField.setText(!rs.wasNull() ? String.valueOf(gpa) : "");
                
                java.sql.Date dob = rs.getDate("date_of_birth");
                dobField.setText(dob != null ? dob.toString() : "");
                
                JOptionPane.showMessageDialog(this, """
                                                     Student data loaded from MySQL.
                                                    Update fields and click 'Add Student' to save changes.
                                                    Note: This will create a new record. For update, you need to delete old one first.""",
                    "Info", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    //  This method deletes data FROM MySQL
    private void deleteStudent() throws SQLException {
        String studentId = JOptionPane.showInputDialog(this, "Enter Student ID to delete:");
        if (studentId == null || studentId.trim().isEmpty()) return;
        
        if (!studentExists(studentId)) {
            JOptionPane.showMessageDialog(this, "Student not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            " Are you sure you want to delete student " + studentId + "?\n" +
            "This will permanently remove the data from MySQL database!",
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM students WHERE student_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, studentId);
                int rowsDeleted = pstmt.executeUpdate();
                
                if (rowsDeleted > 0) {
                    JOptionPane.showMessageDialog(this, 
                        " Student " + studentId + " deleted successfully!\n" +
                        "Data removed from MySQL database.", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
    }

    private void displayResultsInTable(ResultSet rs, String title) throws SQLException {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Student ID");
        model.addColumn("First Name");
        model.addColumn("Last Name");
        model.addColumn("Major");
        model.addColumn("Phone");
        model.addColumn("GPA");
        model.addColumn("Date of Birth");
        model.addColumn("Created At");
        
        int count = 0;
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getInt("id"));
            row.add(rs.getString("student_id"));
            row.add(rs.getString("first_name"));
            row.add(rs.getString("last_name"));
            
            String major = rs.getString("major");
            row.add(major != null ? major : "");
            
            String phone = rs.getString("phone");
            row.add(phone != null ? phone : "");
            
            double gpa = rs.getDouble("gpa");
            row.add(!rs.wasNull() ? String.format("%.2f", gpa) : "");
            
            java.sql.Date dob = rs.getDate("date_of_birth");
            row.add(dob != null ? dob.toString() : "");
            
            row.add(rs.getTimestamp("created_at").toString());
            
            model.addRow(row);
            count++;
        }
        
        if (count == 0) {
            JOptionPane.showMessageDialog(this, "No records found in MySQL database.", title, JOptionPane.INFORMATION_MESSAGE);
        } else {
            JTable table = new JTable(model);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            table.getColumnModel().getColumn(0).setPreferredWidth(40);
            table.getColumnModel().getColumn(1).setPreferredWidth(80);
            table.getColumnModel().getColumn(2).setPreferredWidth(100);
            table.getColumnModel().getColumn(3).setPreferredWidth(100);
            table.getColumnModel().getColumn(4).setPreferredWidth(120);
            table.getColumnModel().getColumn(5).setPreferredWidth(100);
            table.getColumnModel().getColumn(6).setPreferredWidth(60);
            table.getColumnModel().getColumn(7).setPreferredWidth(100);
            table.getColumnModel().getColumn(8).setPreferredWidth(150);
            
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(900, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                title + " (" + count + " records from MySQL)", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearForm() {
        studentIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        majorField.setText("");
        phoneField.setText("");
        gpaField.setText("");
        dobField.setText("");
        studentIdField.requestFocus();
    }
}