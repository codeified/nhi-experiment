package com.nhi.experiment.azure;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Path checks that keep private lab inputs (raw export, mapping file, key) outside the repository. */
final class LabPaths {
    private LabPaths() { }

    /** True if {@code path} is {@code root} or below it, after resolving symbolic links where the path exists. */
    static boolean isInside(Path path, Path root) {
        if (root == null) return false;
        Path p = real(path), r = real(root);
        return p.startsWith(r);
    }

    private static Path real(Path p) {
        Path abs = p.toAbsolutePath().normalize();
        try { return Files.exists(abs) ? abs.toRealPath() : abs; }
        catch (IOException e) { return abs; }
    }
}
