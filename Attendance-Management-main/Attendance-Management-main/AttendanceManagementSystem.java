import java.sql.*;
import java.util.*;

class User {
    private int id;
    private String name;
    private String role;

    public User(int id, String name, String role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public User(String name, String role) {
        this.name = name;
        this.role = role;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
}

class AttendanceDao {
    private Connection conn;

    public AttendanceDao() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/attendance_db", "root", "Rohith_2004"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addUser(User user) {
        String sql = "INSERT INTO users (name, role) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getRole());
            ps.executeUpdate();
            System.out.println("User added successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void markAttendance(int userId, String status) {
        String sql = "INSERT INTO attendance (user_id, date, status) VALUES (?, CURDATE(), ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, status);
            ps.executeUpdate();
            System.out.println("Attendance marked.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAttendance() {
        String sql = "SELECT a.id, u.name, u.role, a.date, a.status " +
                "FROM attendance a JOIN users u ON a.user_id = u.id";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\nAttendance Records:");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") +
                        ", Name: " + rs.getString("name") +
                        ", Role: " + rs.getString("role") +
                        ", Date: " + rs.getDate("date") +
                        ", Status: " + rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getUserIdByName(String name) {
        String sql = "SELECT id FROM users WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}

class AttendanceService {
    private AttendanceDao dao = new AttendanceDao();

    public void addUser(String name, String role) {
        dao.addUser(new User(name, role));
    }

    public void markAttendance(String name, String status) {
        int id = dao.getUserIdByName(name);
        if (id != -1) {
            dao.markAttendance(id, status);
        } else {
            System.out.println("User not found.");
        }
    }

    public void viewAttendance() {
        dao.viewAttendance();
    }
}

public class AttendanceManagementSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AttendanceService service = new AttendanceService();

        while (true) {
            System.out.println("\n=== Attendance Management System ===");
            System.out.println("1. Add User");
            System.out.println("2. Mark Attendance");
            System.out.println("3. View Attendance");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Role (Admin/Student/Faculty): ");
                    String role = sc.nextLine();
                    service.addUser(name, role);
                    break;
                case 2:
                    System.out.print("Enter User Name: ");
                    String uname = sc.nextLine();
                    System.out.print("Enter Status (Present/Absent): ");
                    String status = sc.nextLine();
                    service.markAttendance(uname, status);
                    break;
                case 3:
                    service.viewAttendance();
                    break;
                case 4:
                    System.out.println("Exiting.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
