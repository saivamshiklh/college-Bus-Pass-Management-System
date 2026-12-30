import java.io.IOException;
import java.util.*;

public class BusPassService {
    private final List<Student> students;
    private final List<BusPass> passes;
    private final FileManager files;
    private final String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
    private final String[] routes = {"North","South","East"};
    private int nextStudentId = 1;
    private int nextPassId = 1;

    public BusPassService(FileManager files) throws IOException {
        this.files = files;
        students = files.loadStudents();
        passes = files.loadPasses(students);
        for (Student s : students) nextStudentId = Math.max(nextStudentId, s.getId() + 1);
        for (BusPass p : passes) nextPassId = Math.max(nextPassId, p.getId() + 1);
    }
    public List<Student> getStudents() { return Collections.unmodifiableList(students); }
    public List<BusPass> getPasses() { return Collections.unmodifiableList(passes); }
    public String monthName(int month) { return months[month - 1]; }
    public String[] getRoutes() { return routes.clone(); }

    private boolean validText(String s) {
        return s != null && !s.isBlank() && !s.contains("|") && !s.contains("\n") && !s.contains("\r");
    }
    public Student registerStudent(String name, String dept) throws IOException {
        if (!validText(name) || !validText(dept)) throw new IllegalArgumentException("Name and department are required; | is not allowed.");
        Student s = new Student(nextStudentId, name.trim(), dept.trim());
        students.add(s);
        try { files.saveStudents(students); }
        catch (IOException ex) { students.remove(s); throw ex; }
        nextStudentId++;
        return s;
    }
    public boolean hasCurrentPass(int sid, int year, int month) {
        for (BusPass p : passes)
            if (p.getStudentId() == sid && p.getYear() == year && p.getMonth() == month
                    && p.getStatus() != PassStatus.CANCELLED) return true;
        return false;
    }
    public BusPass requestPass(int sid, int year, int month, int routeChoice) throws IOException {
        if (findStudent(sid) == null) throw new IllegalArgumentException("Student ID not found.");
        if (year < 2000 || year > 2100 || month < 1 || month > 12 || routeChoice < 1 || routeChoice > 3)
            throw new IllegalArgumentException("Invalid year, month, or route.");
        if (hasCurrentPass(sid, year, month)) throw new IllegalArgumentException("You already have a current pass for this month.");
        BusPass p = new BusPass(nextPassId, sid, year, month, routes[routeChoice - 1], PassStatus.PENDING);
        passes.add(p);
        try { files.savePasses(passes); }
        catch (IOException ex) { passes.remove(p); throw ex; }
        nextPassId++;
        return p;
    }
    public Student findStudent(int id) {
        for (Student s : students) if (s.getId() == id) return s;
        return null;
    }
    public BusPass findPass(int id) {
        for (BusPass p : passes) if (p.getId() == id) return p;
        return null;
    }
    public boolean approve(int passId) throws IOException {
        BusPass p = findPass(passId);
        if (p == null || p.getStatus() != PassStatus.PENDING) return false;
        p.approve();
        try { files.savePasses(passes); }
        catch (IOException ex) { p.cancel(); throw ex; }
        return true;
    }
    public boolean cancel(int passId, int studentId) throws IOException {
        BusPass p = findPass(passId);
        if (p == null || p.getStudentId() != studentId || p.getStatus() == PassStatus.CANCELLED) return false;
        PassStatus old = p.getStatus();
        p.cancel();
        try { files.savePasses(passes); }
        catch (IOException ex) {
            // Restore the previous state if the file update fails.
            if (old == PassStatus.APPROVED) p.approve();
            throw ex;
        }
        return true;
    }
    public List<String> buildMonthlyReport(int year, int month) {
        int pending = 0, approved = 0, cancelled = 0;
        int[] byRoute = new int[routes.length];
        Set<Integer> approvedStudents = new HashSet<>();
        for (BusPass p : passes) {
            if (p.getYear() != year || p.getMonth() != month) continue;
            if (p.getStatus() == PassStatus.PENDING) pending++;
            if (p.getStatus() == PassStatus.APPROVED) {
                approved++;
                approvedStudents.add(p.getStudentId());
                for (int i = 0; i < routes.length; i++)
                    if (routes[i].equals(p.getRoute())) byRoute[i]++;
            }
            if (p.getStatus() == PassStatus.CANCELLED) cancelled++;
        }
        List<String> report = new ArrayList<>();
        report.add("COLLEGE BUS PASS MONTHLY REPORT");
        report.add("Period: " + monthName(month) + " " + year);
        report.add("Pending requests: " + pending);
        report.add("Approved requests: " + approved);
        report.add("Cancelled requests: " + cancelled);
        report.add("Approved North passes: " + byRoute[0]);
        report.add("Approved South passes: " + byRoute[1]);
        report.add("Approved East passes: " + byRoute[2]);
        report.add("Distinct approved students: " + approvedStudents.size());
        return report;
    }
    public void saveReport(int year, int month) throws IOException {
        files.saveReport(buildMonthlyReport(year, month));
    }
}
