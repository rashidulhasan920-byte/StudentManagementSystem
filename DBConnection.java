import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

// ============================================================================
// 1. DATABASE CONNECTION & MAIN CLASS (ফাইলের নামের সাথে মিল রেখে এটি public)
// ============================================================================
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/student_management";
    private static final String USER = "root"; 
    private static final String PASSWORD = ""; // আপনার MySQL পাসওয়ার্ড এখানে দিন

    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}

// ============================================================================
// 2. LOGIN FORM
// ============================================================================
class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginForm() {
        setTitle("স্টুডেন্ট ম্যানেজমেন্ট - Login");
        setSize(380, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblUser = new JLabel("Username:"); lblUser.setBounds(40, 40, 80, 25); add(lblUser);
        txtUsername = new JTextField(); txtUsername.setBounds(130, 40, 180, 25); add(txtUsername);

        JLabel lblPass = new JLabel("Password:"); lblPass.setBounds(40, 80, 80, 25); add(lblPass);
        txtPassword = new JPasswordField(); txtPassword.setBounds(130, 80, 180, 25); add(txtPassword);

        JButton btnLogin = new JButton("Login"); btnLogin.setBounds(60, 140, 100, 30); add(btnLogin);
        JButton btnRegister = new JButton("Register"); btnRegister.setBounds(180, 140, 100, 30); add(btnRegister);

        btnLogin.addActionListener(e -> {
            String user = txtUsername.getText();
            String pass = new String(txtPassword.getPassword());
            
            String query = "SELECT * FROM users WHERE username = ? AND password = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, user);
                stmt.setString(2, pass);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + rs.getString("fullname"));
                    new Dashboard().setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Username or Password!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) { ex.printStackTrace(); }
        });

        btnRegister.addActionListener(e -> {
            new RegisterForm().setVisible(true);
            this.dispose();
        });
    }
}

// ============================================================================
// 3. REGISTER FORM
// ============================================================================
class RegisterForm extends JFrame {
    private JTextField txtFullname, txtUsername;
    private JPasswordField txtPassword;

    public RegisterForm() {
        setTitle("স্টুডেন্ট ম্যানেজমেন্ট - Register");
        setSize(380, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblFull = new JLabel("Full Name:"); lblFull.setBounds(40, 40, 80, 25); add(lblFull);
        txtFullname = new JTextField(); txtFullname.setBounds(130, 40, 180, 25); add(txtFullname);

        JLabel lblUser = new JLabel("Username:"); lblUser.setBounds(40, 80, 80, 25); add(lblUser);
        txtUsername = new JTextField(); txtUsername.setBounds(130, 80, 180, 25); add(txtUsername);

        JLabel lblPass = new JLabel("Password:"); lblPass.setBounds(40, 120, 80, 25); add(lblPass);
        txtPassword = new JPasswordField(); txtPassword.setBounds(130, 120, 180, 25); add(txtPassword);

        JButton btnSubmit = new JButton("Submit"); btnSubmit.setBounds(60, 180, 100, 30); add(btnSubmit);
        JButton btnBack = new JButton("Back"); btnBack.setBounds(180, 180, 100, 30); add(btnBack);

        btnSubmit.addActionListener(e -> {
            String query = "INSERT INTO users (fullname, username, password) VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, txtFullname.getText());
                stmt.setString(2, txtUsername.getText());
                stmt.setString(3, new String(txtPassword.getPassword()));
                if(stmt.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Registration Successful!");
                    new LoginForm().setVisible(true);
                    this.dispose();
                }
            } catch (SQLException ex) { 
                JOptionPane.showMessageDialog(this, "Username already exists!");
            }
        });

        btnBack.addActionListener(e -> {
            new LoginForm().setVisible(true);
            this.dispose();
        });
    }
}

// ============================================================================
// 4. MAIN DASHBOARD PANEL (Add Course ও View Courses বাটনসহ আপডেট করা)
// ============================================================================
class Dashboard extends JFrame {
    private JPanel sidebarPanel, contentPanel;
    private CardLayout cardLayout;

    public Dashboard() {
        setTitle("Student Management System Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new GridLayout(11, 1, 4, 4)); // বাটন সংখ্যা এখন ১১টি
        sidebarPanel.setBackground(Color.DARK_GRAY);
        sidebarPanel.setPreferredSize(new Dimension(200, 700));

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        JButton btnAddStd = createMenuButton("Add Student");
        JButton btnViewStd = createMenuButton("View Students");
        JButton btnUpdateStd = createMenuButton("Update Student");
        JButton btnDeleteStd = createMenuButton("Delete Student");
        JButton btnSearchStd = createMenuButton("Search Student");
        JButton btnAddCourse = createMenuButton("Add Course");     // 🆕 আলাদা বাটন ১
        JButton btnViewCourse = createMenuButton("View Courses");   // 🆕 আলাদা বাটন ২
        JButton btnAttendance = createMenuButton("Attendance");
        JButton btnResult = createMenuButton("Results");
        JButton btnFees = createMenuButton("Fees & Payments");
        JButton btnLogout = createMenuButton("Logout");

        sidebarPanel.add(btnAddStd); sidebarPanel.add(btnViewStd); sidebarPanel.add(btnUpdateStd);
        sidebarPanel.add(btnDeleteStd); sidebarPanel.add(btnSearchStd); 
        sidebarPanel.add(btnAddCourse); sidebarPanel.add(btnViewCourse); // সাইডবারে অ্যাড করা হলো
        sidebarPanel.add(btnAttendance); sidebarPanel.add(btnResult); sidebarPanel.add(btnFees); sidebarPanel.add(btnLogout);

        contentPanel.add(new AddStudentPanel(), "AddStudent");
        contentPanel.add(new ViewStudentPanel(), "ViewStudent");
        contentPanel.add(new UpdateStudentPanel(), "UpdateStudent");
        contentPanel.add(new DeleteStudentPanel(), "DeleteStudent");
        contentPanel.add(new SearchStudentPanel(), "SearchStudent");
        contentPanel.add(new AddCoursePanel(), "AddCourse");       // 🆕 প্যানেল ১ রেজিস্টার
        contentPanel.add(new ViewCoursePanel(), "ViewCourse");     // 🆕 প্যানেল ২ রেজিস্টার
        contentPanel.add(new AttendancePanel(), "Attendance");
        contentPanel.add(new ResultPanel(), "Result");
        contentPanel.add(new FeesPanel(), "Fees");

        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        btnAddStd.addActionListener(e -> cardLayout.show(contentPanel, "AddStudent"));
        btnViewStd.addActionListener(e -> cardLayout.show(contentPanel, "ViewStudent"));
        btnUpdateStd.addActionListener(e -> cardLayout.show(contentPanel, "UpdateStudent"));
        btnDeleteStd.addActionListener(e -> cardLayout.show(contentPanel, "DeleteStudent"));
        btnSearchStd.addActionListener(e -> cardLayout.show(contentPanel, "SearchStudent"));
        btnAddCourse.addActionListener(e -> cardLayout.show(contentPanel, "AddCourse")); 
        btnViewCourse.addActionListener(e -> cardLayout.show(contentPanel, "ViewCourse")); 
        btnAttendance.addActionListener(e -> cardLayout.show(contentPanel, "Attendance"));
        btnResult.addActionListener(e -> cardLayout.show(contentPanel, "Result"));
        btnFees.addActionListener(e -> cardLayout.show(contentPanel, "Fees"));
        btnLogout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            this.dispose();
        });
    }

    private JButton createMenuButton(String title) {
        JButton btn = new JButton(title);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(60, 63, 65));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        return btn;
    }
}

// ============================================================================
// 5. SUB PANELS 
// ============================================================================

// A. Add Student
class AddStudentPanel extends JPanel {
    private JTextField txtName, txtDept, txtEmail, txtPhone, txtAddress;
    public AddStudentPanel() {
        setLayout(null);
        JLabel title = new JLabel("ADD NEW STUDENT"); title.setFont(new Font("Arial", Font.BOLD, 16)); title.setBounds(30, 20, 200, 30); add(title);

        int y = 70;
        addLabelAndField("Name:", txtName = new JTextField(), y); y+=40;
        addLabelAndField("Department:", txtDept = new JTextField(), y); y+=40;
        addLabelAndField("Email:", txtEmail = new JTextField(), y); y+=40;
        addLabelAndField("Phone:", txtPhone = new JTextField(), y); y+=40;
        addLabelAndField("Address:", txtAddress = new JTextField(), y); y+=50;

        JButton btnSave = new JButton("Save Student"); btnSave.setBounds(150, y, 150, 30); add(btnSave);
        btnSave.addActionListener(e -> {
            String q = "INSERT INTO students (student_name, department, email, phone, address) VALUES (?,?,?,?,?)";
            try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement(q)) {
                s.setString(1, txtName.getText()); s.setString(2, txtDept.getText()); s.setString(3, txtEmail.getText()); s.setString(4, txtPhone.getText()); s.setString(5, txtAddress.getText());
                if(s.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Student Added Successfully!");
                    txtName.setText(""); txtDept.setText(""); txtEmail.setText(""); txtPhone.setText(""); txtAddress.setText("");
                }
            } catch (SQLException ex) { ex.printStackTrace(); }
        });
    }
    private void addLabelAndField(String labelText, JTextField field, int y) {
        JLabel lbl = new JLabel(labelText); lbl.setBounds(30, y, 100, 25); add(lbl);
        field.setBounds(150, y, 250, 25); add(field);
    }
}

// B. View Students
class ViewStudentPanel extends JPanel {
    private JTable table; private DefaultTableModel model;
    public ViewStudentPanel() {
        setLayout(new BorderLayout());
        String[] cols = {"Student ID", "Name", "Department", "Email", "Phone", "Address"};
        model = new DefaultTableModel(cols, 0); table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh Data"); add(btnRefresh, BorderLayout.SOUTH);
        btnRefresh.addActionListener(e -> loadData());
        loadData();
    }
    private void loadData() {
        model.setRowCount(0);
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT * FROM students")) {
            while(rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6)});
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }
}

// C. Update Student
class UpdateStudentPanel extends JPanel {
    private JTextField txtId, txtName, txtDept, txtEmail, txtPhone, txtAddress;
    public UpdateStudentPanel() {
        setLayout(null);
        JLabel title = new JLabel("UPDATE STUDENT DETAILS"); title.setFont(new Font("Arial", Font.BOLD, 16)); title.setBounds(30, 20, 250, 30); add(title);

        JLabel lblId = new JLabel("Enter Student ID:"); lblId.setBounds(30, 70, 120, 25); add(lblId);
        txtId = new JTextField(); txtId.setBounds(160, 70, 100, 25); add(txtId);
        JButton btnLoad = new JButton("Fetch Data"); btnLoad.setBounds(280, 70, 110, 25); add(btnLoad);

        int y = 120;
        addLabelAndField("Name:", txtName = new JTextField(), y); y+=40;
        addLabelAndField("Department:", txtDept = new JTextField(), y); y+=40;
        addLabelAndField("Email:", txtEmail = new JTextField(), y); y+=40;
        addLabelAndField("Phone:", txtPhone = new JTextField(), y); y+=40;
        addLabelAndField("Address:", txtAddress = new JTextField(), y); y+=50;

        JButton btnUpdate = new JButton("Update Records"); btnUpdate.setBounds(160, y, 150, 30); add(btnUpdate);

        btnLoad.addActionListener(e -> {
            try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement("SELECT * FROM students WHERE student_id=?")) {
                s.setInt(1, Integer.parseInt(txtId.getText()));
                ResultSet rs = s.executeQuery();
                if(rs.next()) {
                    txtName.setText(rs.getString(2)); txtDept.setText(rs.getString(3)); txtEmail.setText(rs.getString(4)); txtPhone.setText(rs.getString(5)); txtAddress.setText(rs.getString(6));
                } else { JOptionPane.showMessageDialog(this, "Student Not Found!"); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid ID Format!"); }
        });

        btnUpdate.addActionListener(e -> {
            String q = "UPDATE students SET student_name=?, department=?, email=?, phone=?, address=? WHERE student_id=?";
            try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement(q)) {
                s.setString(1, txtName.getText()); s.setString(2, txtDept.getText()); s.setString(3, txtEmail.getText()); s.setString(4, txtPhone.getText()); s.setString(5, txtAddress.getText()); s.setInt(6, Integer.parseInt(txtId.getText()));
                if(s.executeUpdate() > 0) JOptionPane.showMessageDialog(this, "Record Updated Successfully!");
            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }
    private void addLabelAndField(String labelText, JTextField field, int y) {
        JLabel lbl = new JLabel(labelText); lbl.setBounds(30, y, 100, 25); add(lbl);
        field.setBounds(160, y, 230, 25); add(field);
    }
}

// D. Delete Student
class DeleteStudentPanel extends JPanel {
    private JTextField txtId;
    public DeleteStudentPanel() {
        setLayout(null);
        JLabel title = new JLabel("DELETE STUDENT RECORD"); title.setFont(new Font("Arial", Font.BOLD, 16)); title.setBounds(30, 20, 250, 30); add(title);

        JLabel lblId = new JLabel("Enter Student ID to Delete:"); lblId.setBounds(30, 80, 180, 25); add(lblId);
        txtId = new JTextField(); txtId.setBounds(210, 80, 120, 25); add(txtId);

        JButton btnDelete = new JButton("Delete Now"); btnDelete.setBounds(100, 140, 150, 35); btnDelete.setBackground(Color.RED); btnDelete.setForeground(Color.WHITE); add(btnDelete);

        btnDelete.addActionListener(e -> {
            if(txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a Student ID");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this student?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement("DELETE FROM students WHERE student_id=?")) {
                    s.setInt(1, Integer.parseInt(txtId.getText()));
                    if(s.executeUpdate() > 0) { JOptionPane.showMessageDialog(this, "Deleted Successfully!"); txtId.setText(""); }
                    else { JOptionPane.showMessageDialog(this, "No Student found with this ID."); }
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Database Integrity Error / Invalid ID!"); }
            }
        });
    }
}

// E. Search Student
class SearchStudentPanel extends JPanel {
    private JTextField txtSearch; private JTable table; private DefaultTableModel model;
    public SearchStudentPanel() {
        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search by ID, Name or Dept:"));
        txtSearch = new JTextField(20); topPanel.add(txtSearch);
        JButton btnSearch = new JButton("Search"); topPanel.add(btnSearch);
        add(topPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Department", "Email", "Phone", "Address"};
        model = new DefaultTableModel(cols, 0); table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> {
            model.setRowCount(0); 
            String searchText = txtSearch.getText().trim();
            if(searchText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter something to search!");
                return;
            }
            String keyword = "%" + searchText + "%";
            String query = "SELECT * FROM students WHERE CAST(student_id AS CHAR) LIKE ? OR student_name LIKE ? OR department LIKE ?";
            try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement(query)) {
                s.setString(1, keyword); s.setString(2, keyword); s.setString(3, keyword);
                ResultSet rs = s.executeQuery();
                boolean dataFound = false;
                while(rs.next()) {
                    dataFound = true;
                    model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6)});
                }
                if(!dataFound) { JOptionPane.showMessageDialog(this, "No matching record found!"); }
            } catch (SQLException ex) { 
                JOptionPane.showMessageDialog(this, "Database SQL Error: " + ex.getMessage());
            }
        });
    }
}

// ============================================================================
// 🆕 প্যানেল ১: Add Course Panel
// ============================================================================
class AddCoursePanel extends JPanel {
    private JTextField txtCourseId, txtCourseName, txtCredits;
    public AddCoursePanel() {
        setLayout(null);
        JLabel title = new JLabel("ADD NEW COURSE"); title.setFont(new Font("Arial", Font.BOLD, 16)); title.setBounds(30, 20, 250, 30); add(title);

        JLabel l1 = new JLabel("Course ID (Int):"); l1.setBounds(30, 80, 120, 25); add(l1);
        txtCourseId = new JTextField(); txtCourseId.setBounds(160, 80, 180, 25); add(txtCourseId);

        JLabel l2 = new JLabel("Course Name:"); l2.setBounds(30, 120, 120, 25); add(l2);
        txtCourseName = new JTextField(); txtCourseName.setBounds(160, 120, 180, 25); add(txtCourseName);

        JLabel l3 = new JLabel("Credits:"); l3.setBounds(30, 160, 120, 25); add(l3);
        txtCredits = new JTextField(); txtCredits.setBounds(160, 160, 180, 25); add(txtCredits);

        JButton btnSaveCourse = new JButton("Add Course"); btnSaveCourse.setBounds(120, 220, 130, 30); add(btnSaveCourse);

        btnSaveCourse.addActionListener(e -> {
            String q = "INSERT INTO courses (course_id, course_name, credits) VALUES (?, ?, ?)";
            try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement(q)) {
                s.setInt(1, Integer.parseInt(txtCourseId.getText().trim()));
                s.setString(2, txtCourseName.getText().trim());
                s.setInt(3, Integer.parseInt(txtCredits.getText().trim()));
                
                if(s.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Course Added Successfully!");
                    txtCourseId.setText(""); txtCourseName.setText(""); txtCredits.setText("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error! Course ID might already exist or 'courses' table doesn't exist in Database.");
                ex.printStackTrace();
            }
        });
    }
}

// ============================================================================
// 🆕 প্যানেল ২: View Courses Panel (সব কোর্স একনজরে দেখার জন্য)
// ============================================================================
class ViewCoursePanel extends JPanel {
    private JTable table; private DefaultTableModel model;
    public ViewCoursePanel() {
        setLayout(new BorderLayout());
        String[] cols = {"Course ID", "Course Name", "Credits"};
        model = new DefaultTableModel(cols, 0); table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh Course Data"); add(btnRefresh, BorderLayout.SOUTH);
        btnRefresh.addActionListener(e -> loadCourseData());
        loadCourseData();
    }
    private void loadCourseData() {
        model.setRowCount(0);
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT * FROM courses")) {
            while(rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getInt(3)});
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }
}

// F. Attendance Panel 
class AttendancePanel extends JPanel {
    private JTextField txtId, txtDate; private JComboBox<String> cmbStatus;
    public AttendancePanel() {
        setLayout(null);
        JLabel title = new JLabel("STUDENT ATTENDANCE"); title.setFont(new Font("Arial", Font.BOLD, 16)); title.setBounds(30, 20, 250, 30); add(title);

        JLabel lbl1 = new JLabel("Student ID:"); lbl1.setBounds(30, 70, 100, 25); add(lbl1);
        txtId = new JTextField(); txtId.setBounds(150, 70, 150, 25); add(txtId);

        JLabel lbl2 = new JLabel("Date (YYYY-MM-DD):"); lbl2.setBounds(30, 110, 120, 25); add(lbl2);
        txtDate = new JTextField(); txtDate.setBounds(150, 110, 150, 25); add(txtDate);

        java.time.LocalDate today = java.time.LocalDate.now();
        txtDate.setText(today.toString()); 

        JLabel lbl3 = new JLabel("Status:"); lbl3.setBounds(30, 150, 100, 25); add(lbl3);
        cmbStatus = new JComboBox<>(new String[]{"Present", "Absent"}); cmbStatus.setBounds(150, 150, 150, 25); add(cmbStatus);

        JButton btnSave = new JButton("Submit Attendance"); btnSave.setBounds(100, 200, 160, 30); add(btnSave);
        btnSave.addActionListener(e -> {
            try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement("INSERT INTO attendance (student_id, attendance_date, status) VALUES (?,?,?)")) {
                s.setInt(1, Integer.parseInt(txtId.getText().trim()));
                s.setString(2, txtDate.getText().trim());
                s.setString(3, cmbStatus.getSelectedItem().toString());
                if(s.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Attendance Logged Successfully!");
                    txtId.setText("");
                }
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(this, "Error! Verify Student ID exists."); 
            }
        });
    }
}

// G. Result Panel 
class ResultPanel extends JPanel {
    private JTextField txtStdId, txtCourseId, txtMarks, txtGrade;
    public ResultPanel() {
        setLayout(null);
        JLabel title = new JLabel("EXAM GRADING & RESULTS"); title.setFont(new Font("Arial", Font.BOLD, 16)); title.setBounds(30, 20, 250, 30); add(title);

        JLabel l1 = new JLabel("Student ID:"); l1.setBounds(30, 70, 100, 25); add(l1);
        txtStdId = new JTextField(); txtStdId.setBounds(150, 70, 150, 25); add(txtStdId);

        JLabel l2 = new JLabel("Course ID:"); l2.setBounds(30, 110, 100, 25); add(l2);
        txtCourseId = new JTextField(); txtCourseId.setBounds(150, 110, 150, 25); add(txtCourseId);

        JLabel l3 = new JLabel("Marks:"); l3.setBounds(30, 150, 100, 25); add(l3);
        txtMarks = new JTextField(); txtMarks.setBounds(150, 150, 150, 25); add(txtMarks);

        JLabel l4 = new JLabel("Grade:"); l4.setBounds(30, 190, 100, 25); add(l4);
        txtGrade = new JTextField(); txtGrade.setBounds(150, 190, 150, 25); add(txtGrade);

        JButton btnSave = new JButton("Publish Result"); btnSave.setBounds(100, 240, 150, 30); add(btnSave);
        btnSave.addActionListener(e -> {
            String stdIdStr = txtStdId.getText().trim();
            String courseIdStr = txtCourseId.getText().trim();
            if(stdIdStr.isEmpty() || courseIdStr.isEmpty() || txtMarks.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all fields!");
                return;
            }
            try (Connection c = DBConnection.getConnection(); 
                 PreparedStatement s = c.prepareStatement("INSERT INTO results (student_id, course_id, marks, grade) VALUES (?,?,?,?)")) {
                s.setInt(1, Integer.parseInt(stdIdStr));
                s.setInt(2, Integer.parseInt(courseIdStr));
                s.setDouble(3, Double.parseDouble(txtMarks.getText().trim()));
                s.setString(4, txtGrade.getText().trim());
                if(s.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Result Added Successfully!");
                    txtStdId.setText(""); txtCourseId.setText(""); txtMarks.setText(""); txtGrade.setText("");
                }
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1452) {
                    JOptionPane.showMessageDialog(this, "Error: Student ID or Course ID does not exist in the system!", "Database Restriction", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter numeric values for ID and Marks!", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

// H. Fees Panel
class FeesPanel extends JPanel {
    private JTextField txtStdId, txtAmount, txtDate; private JComboBox<String> cmbStatus;
    public FeesPanel() {
        setLayout(null);
        JLabel title = new JLabel("TUITION & FEES RECORD"); title.setFont(new Font("Arial", Font.BOLD, 16)); title.setBounds(30, 20, 250, 30); add(title);

        JLabel l1 = new JLabel("Student ID:"); l1.setBounds(30, 70, 100, 25); add(l1);
        txtStdId = new JTextField(); txtStdId.setBounds(150, 70, 150, 25); add(txtStdId);

        JLabel l2 = new JLabel("Amount:"); l2.setBounds(30, 110, 100, 25); add(l2);
        txtAmount = new JTextField(); txtAmount.setBounds(150, 110, 150, 25); add(txtAmount);

        JLabel l3 = new JLabel("Payment Date:"); l3.setBounds(30, 150, 100, 25); add(l3);
        txtDate = new JTextField(); txtDate.setBounds(150, 150, 150, 25); add(txtDate);

        JLabel l4 = new JLabel("Status:"); l4.setBounds(30, 190, 100, 25); add(l4);
        cmbStatus = new JComboBox<>(new String[]{"Paid", "Unpaid"}); cmbStatus.setBounds(150, 190, 150, 25); add(cmbStatus);

        JButton btnSave = new JButton("Record Payment"); btnSave.setBounds(100, 240, 150, 30); add(btnSave);
        btnSave.addActionListener(e -> {
            try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement("INSERT INTO fees (student_id, amount, payment_date, status) VALUES (?,?,?,?)")) {
                s.setInt(1, Integer.parseInt(txtStdId.getText().trim()));
                s.setDouble(2, Double.parseDouble(txtAmount.getText().trim()));
                s.setString(3, txtDate.getText().isEmpty() ? null : txtDate.getText().trim());
                s.setString(4, cmbStatus.getSelectedItem().toString());
                if(s.executeUpdate() > 0) JOptionPane.showMessageDialog(this, "Fee invoice saved!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error inserting values! Ensure student ID exists."); }
        });
    }
}