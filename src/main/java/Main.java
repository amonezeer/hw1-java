import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.*;

public class Main {
    public static void main(String[] args) throws IOException {
        Map<String, Long> map = new HashMap<>();

        String root = System.getProperty("os.name").toLowerCase().contains("win") ? "C:\\" : "/";

        Files.walkFileTree(Paths.get(root), new SimpleFileVisitor<Path>() {
            public FileVisitResult visitFile(Path f, BasicFileAttributes a) {
                String name = f.getFileName().toString();
                int i = name.lastIndexOf('.');
                String ext = (i > 0 && i < name.length() - 1) ? name.substring(i + 1).toLowerCase() : "(none)";
                map.merge(ext, 1L, Long::sum);
                return FileVisitResult.CONTINUE;
            }
            public FileVisitResult visitFileFailed(Path f, IOException e) {
                return FileVisitResult.CONTINUE;
            }
        });

        List<Map.Entry<String, Long>> top = map.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(50).collect(Collectors.toList());

        String sep = "+----+----------------------+----------+";
        System.out.println(sep);
        System.out.printf("| %-2s | %-20s | %8s |%n", "№", "розширення", "кіл-ть");
        System.out.println(sep);
        for (int i = 0; i < top.size(); i++)
            System.out.printf("| %-2d | %-20s | %,8d |%n", i + 1, top.get(i).getKey(), top.get(i).getValue());
        System.out.println(sep);
        System.out.printf("| %-24s | %,8d |%n", "TOTAL:", map.values().stream().mapToLong(Long::longValue).sum());
        System.out.println(sep);
    }
}