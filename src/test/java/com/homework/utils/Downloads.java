package com.homework.utils;

import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public final class Downloads {

    private Downloads() {}

    public static void ensureExists(Path dir) throws IOException {
        Files.createDirectories(dir);
    }

    public static void clearDirectory(Path dir) throws IOException {
        if (dir == null || !Files.exists(dir)) return;

        try (var stream = Files.list(dir)) {
            List<Path> files = stream.collect(Collectors.toList());
            for (Path p : files) {
                try {
                    if (Files.isDirectory(p)) deleteDirectoryRecursively(p);
                    else Files.deleteIfExists(p);
                } catch (IOException ignored) { }
            }
        }
    }

    private static void deleteDirectoryRecursively(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        try (var walk = Files.walk(dir)) {
            List<Path> paths = walk.sorted(Comparator.reverseOrder()).collect(Collectors.toList());
            for (Path p : paths) {
                try { Files.deleteIfExists(p); } catch (IOException ignored) { }
            }
        }
    }

    public static Set<String> listFilenames(Path dir) throws IOException {
        try (var s = Files.list(dir)) {
            return s.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .collect(Collectors.toSet());
        }
    }

    public static Path waitForNewDownload(Path dir, Set<String> beforeNames, Duration timeout) throws Exception {
        Instant end = Instant.now().plus(timeout);

        while (Instant.now().isBefore(end)) {
            try (var stream = Files.list(dir)) {
                List<Path> candidates = stream
                        .filter(Files::isRegularFile)
                        .filter(p -> !beforeNames.contains(p.getFileName().toString()))
                        .filter(p -> !p.getFileName().toString().endsWith(".crdownload"))
                        .toList();

                for (Path p : candidates) {
                    if (Files.size(p) > 0) return p;
                }
            }
            Thread.sleep(500);
        }

        throw new IllegalStateException("No completed download detected within timeout.");
    }
}
