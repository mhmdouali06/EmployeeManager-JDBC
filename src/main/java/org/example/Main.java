package org.example;



import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private final EmployeeDAO employeeDAO;
    private final Scanner scanner;

    public Main() {
        DBConnection dbConnection = new DBConnection();

        this.employeeDAO = new EmployeeDAO(dbConnection);
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        int choice;

        do {
            printMenu();
            choice = readInt("Votre choix : ");

            switch (choice) {
                case 1 -> handleBatchInsert();
                case 2 -> handleIncreaseSalaryByDepartment();
                case 3 -> handlePagination();
                case 4 -> System.out.println("Au revoir.");
                default -> System.out.println("Choix invalide, essayez encore.");
            }

            System.out.println();

        } while (choice != 4);

        scanner.close();
    }

    private void printMenu() {
        System.out.println("========= MENU EMPLOYÉS =========");
        System.out.println("1. Ajouter des employés en masse");
        System.out.println("2. Augmenter les salaires d'un département");
        System.out.println("3. Afficher les employés paginés");
        System.out.println("4. Quitter");
        System.out.println("=================================");
    }

    private void handleBatchInsert() {
        int count = readInt("Combien d'employés voulez-vous ajouter ? ");

        List<Employee> employees = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            System.out.println("=== Employé " + i + " ===");
            String name = readLine("Nom : ");
            String dept = readLine("Département : ");
            double salary = readDouble("Salaire : ");

            Employee e = new Employee(0, name, dept, salary);
            employees.add(e);
        }

        employeeDAO.insertBatch(employees);
    }

    private void handleIncreaseSalaryByDepartment() {
        String dept = readLine("Département : ");
        double bonus = readDouble("Montant à ajouter au salaire : ");

        employeeDAO.increaseSalaryByDepartment(dept, bonus);
    }

    private void handlePagination() {
        int page = readInt("Numéro de page (1, 2, 3, ...) : ");
        int size = readInt("Taille de la page (nombre d'employés par page) : ");

        var employees = employeeDAO.findPage(page, size);

        if (employees.isEmpty()) {
            System.out.println("Aucun employé trouvé pour cette page.");
        } else {
            System.out.println("=== Page " + page + " ===");
            for (Employee e : employees) {
                System.out.println(e);
            }
        }
    }


    private int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Veuillez entrer un nombre entier valide.");
            }
        }
    }

    private double readDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                double value = Double.parseDouble(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Veuillez entrer un nombre décimal valide.");
            }
        }
    }

    private String readLine(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }
}
