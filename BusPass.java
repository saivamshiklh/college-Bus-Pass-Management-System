public class BusPass {
    private final int id;
    private final int studentId;
    private final int year;
    private final int month;
    private final String route;
    private PassStatus status;

    public BusPass(int id, int studentId, int year, int month, String route, PassStatus status) {
        this.id = id;
        this.studentId = studentId;
        this.year = year;
        this.month = month;
        this.route = route;
        this.status = status;
    }
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getYear() { return year; }
    public int getMonth() { return month; }
    public String getRoute() { return route; }
    public PassStatus getStatus() { return status; }

    public boolean approve() {
        if (status != PassStatus.PENDING) return false;
        status = PassStatus.APPROVED;
        return true;
    }
    public boolean cancel() {
        if (status == PassStatus.CANCELLED) return false;
        status = PassStatus.CANCELLED;
        return true;
    }
    public String toFileLine() {
        return id + "|" + studentId + "|" + year + "|" + month + "|" + route + "|" + status;
    }
}
