import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class FileManager {
    private final Path folder = Paths.get("data");
    private final Path studentsFile = folder.resolve("students.txt");
    private final Path passesFile = folder.resolve("passes.txt");
    private final Path reportFile = folder.resolve("report.txt");

    public FileManager() throws IOException {
        Files.createDirectories(folder);
        if (!Files.exists(studentsFile)) Files.createFile(studentsFile);
        if (!Files.exists(passesFile)) Files.createFile(passesFile);
    }

    public List<Student> loadStudents() throws IOException {
        List<Student> result = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        int lineNo = 0;
        for (String line : Files.readAllLines(studentsFile, StandardCharsets.UTF_8)) {
            lineNo++;
            if (line.isBlank()) continue;
            String[] f = line.split("\\|", -1);
            if (f.length != 3) throw new IOException("students.txt line " + lineNo + ": invalid field count");
            try {
                int id = Integer.parseInt(f[0]);
                if (id <= 0 || !ids.add(id) || f[1].isBlank() || f[2].isBlank()
                        || f[1].contains("|") || f[2].contains("|"))
                    throw new IllegalArgumentException();
                result.add(new Student(id, f[1], f[2]));
            } catch (RuntimeException ex) {
                throw new IOException("students.txt line " + lineNo + ": invalid student record");
            }
        }
        return result;
    }

    public List<BusPass> loadPasses(List<Student> students) throws IOException {
        List<BusPass> result = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        Set<String> currentPairs = new HashSet<>();
        Set<Integer> studentIds = new HashSet<>();
        for (Student s : students) studentIds.add(s.getId());
        int lineNo = 0;
        for (String line : Files.readAllLines(passesFile, StandardCharsets.UTF_8)) {
            lineNo++;
            if (line.isBlank()) continue;
            String[] f = line.split("\\|", -1);
            if (f.length != 6) throw new IOException("passes.txt line " + lineNo + ": invalid field count");
            try {
                int id = Integer.parseInt(f[0]), sid = Integer.parseInt(f[1]);
                int year = Integer.parseInt(f[2]), month = Integer.parseInt(f[3]);
                PassStatus status = PassStatus.valueOf(f[5]);
                if (id <= 0 || sid <= 0 || !ids.add(id) || !studentIds.contains(sid)
                        || year < 2000 || year > 2100 || month < 1 || month > 12
                        || !List.of("North", "South", "East").contains(f[4]))
                    throw new IllegalArgumentException();
                String pair = sid + "-" + year + "-" + month;
                if (status != PassStatus.CANCELLED && !currentPairs.add(pair))
                    throw new IllegalArgumentException();
                result.add(new BusPass(id, sid, year, month, f[4], status));
            } catch (RuntimeException ex) {
                throw new IOException("passes.txt line " + lineNo + ": invalid pass record");
            }
        }
        return result;
    }

    private void atomicWrite(Path target, List<String> lines) throws IOException {
        Path temp = Files.createTempFile(folder, "write-", ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ex) {
            Files.deleteIfExists(temp);
            throw ex;
        }
    }
    public void saveStudents(List<Student> students) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Student s : students) lines.add(s.getId() + "|" + s.getName() + "|" + s.getDepartment());
        atomicWrite(studentsFile, lines);
    }
    public void savePasses(List<BusPass> passes) throws IOException {
        List<String> lines = new ArrayList<>();
        for (BusPass p : passes) lines.add(p.toFileLine());
        atomicWrite(passesFile, lines);
    }
    public void saveReport(List<String> lines) throws IOException {
        atomicWrite(reportFile, lines);
    }
}
