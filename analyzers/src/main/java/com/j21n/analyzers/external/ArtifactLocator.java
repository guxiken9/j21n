package com.j21n.analyzers.external;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ArtifactLocator {

    private ArtifactLocator() {
    }

    public static List<Path> findArtifacts(Path projectRoot) throws IOException {
        return Files.walk(projectRoot)
                .filter(path -> Files.isDirectory(path) || Files.isRegularFile(path))
                .filter(path -> path.endsWith(Path.of("target", "classes"))
                        || path.toString().endsWith(".jar")
                        || path.toString().endsWith(".war"))
                .toList();
    }
}
