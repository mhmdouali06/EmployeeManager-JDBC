package org.example;



import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class EmployeeDAO {

    private static final Logger LOGGER = Logger.getLogger(EmployeeDAO.class.getName());

    static {
        try {
            FileHandler fh = new FileHandler("app.log", true);
            fh.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fh);
            LOGGER.setUseParentHandlers(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private final DBConnection db;

    public EmployeeDAO(DBConnection db) {
        this.db = db;
    }

    public void insertBatch(List<Employee> employees) {
        String sql = "INSERT INTO employee(name, department, salary) VALUES (?, ?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (Employee e : employees) {
                ps.setString(1, e.getName());
                ps.setString(2, e.getDepartment());
                ps.setDouble(3, e.getSalary());
                ps.addBatch();
            }

            int[] results = ps.executeBatch();
            LOGGER.info("Batch inserted " + results.length + " employees");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Batch insert error", e);
        }
    }

    public void increaseSalaryByDepartment(String department, double bonusAmount) {
        String sql = "UPDATE employee SET salary = salary + ? WHERE department = ?";

        try (Connection conn = db.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, bonusAmount);
                ps.setString(2, department);

                int rows = ps.executeUpdate();
                LOGGER.info("Updated " + rows + " employees in department " + department);

                conn.commit();
                LOGGER.info("Transaction committed for department " + department);
            } catch (SQLException e) {
                conn.rollback();
                LOGGER.log(Level.SEVERE, "Transaction rolled back for department " + department, e);
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Transactional update error", e);
        }
    }

    public List<Employee> findPage(int page, int size) {
        List<Employee> result = new ArrayList<>();

        int offset = (page - 1) * size;
        String sql = "SELECT id, name, department, salary FROM employee ORDER BY id LIMIT ? OFFSET ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, size);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Employee e = new Employee();
                    e.setId(rs.getInt("id"));
                    e.setName(rs.getString("name"));
                    e.setDepartment(rs.getString("department"));
                    e.setSalary(rs.getDouble("salary"));

                    result.add(e);
                }
            }

            LOGGER.info("Loaded page " + page + " (size=" + size + "), " + result.size() + " employees");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Pagination error", e);
        }

        return result;
    }

    public void callIncreaseSalaryProcedure(String department, double bonusAmount) {
        String call = "{ call increase_salary(?, ?) }";

        try (Connection conn = db.getConnection();
             CallableStatement cs = conn.prepareCall(call)) {

            cs.setString(1, department);
            cs.setDouble(2, bonusAmount);
            cs.execute();

            LOGGER.info("Stored procedure increase_salary executed for dept=" + department + ", bonus=" + bonusAmount);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "CallableStatement error", e);
        }
    }
}
