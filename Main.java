import java.io.IOException;
import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static BusPassService service;

    public static void main(String[] args) {
        try {
            service = new BusPassService(new FileManager());
            System.out.println("=== COLLEGE BUS PASS MANAGEMENT SYSTEM ===");
            boolean running = true;
            while (running) {
                System.out.println("\nMAIN MENU\n1. Register student\n2. Admin menu\n3. Student menu\n0. Exit");
                int choice = readInt("Choice: ");
                switch (choice) {
                    case 1 -> registerStudent();
                    case 2 -> adminMenu();
                    case 3 -> studentMenu();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }
            System.out.println("Thank you. Goodbye!");
        } catch (IOException ex) {
            System.out.println("Startup/file error: " + ex.getMessage());
            System.out.println("Correct the data file before running the application again.");
        }
    }
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid number."); }
        }
    }
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isBlank() && !s.contains("|") && !s.contains("\n")) return s;
            System.out.println("Value cannot be blank or contain |.");
        }
    }
    private static void registerStudent() {
        try {
            Student s = service.registerStudent(readText("Student name: "), readText("Department: "));
            System.out.println("Student registered. Your ID is " + s.getId());
        } catch (Exception ex) { System.out.println("Could not register: " + ex.getMessage()); }
    }
    private static void adminMenu() {
        new Admin().showProfile();
        boolean back = false;
        while (!back) {
            System.out.println("\nADMIN MENU\n1. View students\n2. View pass requests\n3. Approve pass\n4. View monthly reports\n0. Back");
            int c = readInt("Choice: ");
            switch (c) {
                case 1 -> {
                    if (service.getStudents().isEmpty()) System.out.println("No records found.");
                    for (Student s : service.getStudents()) s.showProfile();
                }
                case 2 -> {
                    if (service.getPasses().isEmpty()) System.out.println("No records found.");
                    for (BusPass p : service.getPasses()) printPass(p);
                }
                case 3 -> {
                    int id = readInt("Pass ID to approve: ");
                    try { System.out.println(service.approve(id) ? "Pass approved and saved." : "Pass not found or not pending."); }
                    catch (IOException ex) { System.out.println("Save failed: " + ex.getMessage()); }
                }
                case 4 -> monthlyReport();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }
    private static void studentMenu() {
        int sid = readInt("Enter student ID: ");
        Student student = service.findStudent(sid);
        if (student == null) { System.out.println("Student ID not found."); return; }
        student.showProfile();
        boolean back = false;
        while (!back) {
            System.out.println("\nSTUDENT MENU\n1. Request bus pass\n2. View my pass history\n3. Cancel my pass\n0. Back");
            int c = readInt("Choice: ");
            switch (c) {
                case 1 -> requestPass(sid);
                case 2 -> {
                    boolean found = false;
                    for (BusPass p : service.getPasses()) if (p.getStudentId() == sid) { printPass(p); found = true; }
                    if (!found) System.out.println("No records found.");
                }
                case 3 -> {
                    int id = readInt("Pass ID to cancel: ");
                    try { System.out.println(service.cancel(id, sid) ? "Pass cancelled and saved." : "Pass not found, not yours, or already cancelled."); }
                    catch (IOException ex) { System.out.println("Save failed: " + ex.getMessage()); }
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }
    private static void requestPass(int sid) {
        int year;
        do { year = readInt("Year (2000-2100): "); if (year < 2000 || year > 2100) System.out.println("Invalid year."); } while (year < 2000 || year > 2100);
        int month;
        do { month = readInt("Month (1-12): "); if (month < 1 || month > 12) System.out.println("Invalid month."); } while (month < 1 || month > 12);
        System.out.println("Route: 1 North, 2 South, 3 East");
        int route;
        do { route = readInt("Route choice: "); if (route < 1 || route > 3) System.out.println("Invalid route."); } while (route < 1 || route > 3);
        try {
            BusPass p = service.requestPass(sid, year, month, route);
            System.out.println("Pass " + p.getId() + " saved. Status: " + p.getStatus());
        } catch (Exception ex) { System.out.println(ex.getMessage()); }
    }
    private static void monthlyReport() {
        int year = readInt("Report year: "), month = readInt("Report month (1-12): ");
        if (year < 2000 || year > 2100 || month < 1 || month > 12) { System.out.println("Invalid year/month."); return; }
        List<String> report = service.buildMonthlyReport(year, month);
        for (String line : report) System.out.println(line);
        System.out.print("Save report? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            try { service.saveReport(year, month); System.out.println("Saved to data/report.txt"); }
            catch (IOException ex) { System.out.println("Report save failed: " + ex.getMessage()); }
        }
    }
    private static void printPass(BusPass p) {
        System.out.println("Pass ID: " + p.getId() + " | Student ID: " + p.getStudentId()
                + " | " + p.getMonth() + "/" + p.getYear() + " | Route: " + p.getRoute()
                + " | Status: " + p.getStatus());
    }
}
