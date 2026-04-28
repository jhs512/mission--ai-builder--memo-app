package org.example;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ProjectManager {

    public static class Project {
        public String name;
        public String path;

        public Project(String name, String path) {
            this.name = name;
            this.path = path;
        }
    }

    private static final Path STORAGE = Path.of(
            System.getProperty("user.home"), ".notesapp", "projects.txt");

    private final List<Project> projects = new ArrayList<>();
    private Project current;

    public ProjectManager() { load(); }

    public List<Project> getProjects()        { return Collections.unmodifiableList(projects); }
    public Project       getCurrent()         { return current; }
    public void          setCurrent(Project p){ current = p; }

    public void add(Project p) {
        // Avoid duplicates by path
        projects.removeIf(x -> x.path.equalsIgnoreCase(p.path));
        projects.add(0, p); // most-recent first
        save();
    }

    public void remove(Project p) {
        projects.remove(p);
        if (current == p) current = null;
        save();
    }

    // ── Persistence ───────────────────────────────────────────

    private void load() {
        if (!Files.exists(STORAGE)) return;
        try (BufferedReader br = Files.newBufferedReader(STORAGE)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\t", 2);
                if (parts.length == 2) projects.add(new Project(parts[0], parts[1]));
            }
        } catch (IOException ignored) {}
    }

    private void save() {
        try {
            Files.createDirectories(STORAGE.getParent());
            try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(STORAGE))) {
                for (Project p : projects) pw.println(p.name + "\t" + p.path);
            }
        } catch (IOException ignored) {}
    }
}
