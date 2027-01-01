package vn.edu.hcmute.englishweb.service;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import vn.edu.hcmute.englishweb.util.SrtParser;

/** Stores source SRT files outside the public web application directory. */
public final class SrtUploadStorage {
    private final Path directory;

    private SrtUploadStorage(Path directory) {
        this.directory = directory;
    }

    public static SrtUploadStorage fromEnvironment(String webRoot) throws IOException {
        String configured = System.getenv("LESSON_UPLOAD_DIR");
        Path requested = configured == null || configured.isBlank()
                ? Path.of(System.getProperty("user.home"), ".listenlab", "uploads")
                : Path.of(configured.strip());
        return forDirectory(requested, webRoot);
    }

    /** Factory also used by isolated tests to prove that uploads stay outside the web root. */
    public static SrtUploadStorage forDirectory(Path requested, String webRoot) throws IOException {
        if (requested == null) {
            throw new IOException("LESSON_UPLOAD_DIR is not configured.");
        }
        if (webRoot == null || webRoot.isBlank()) {
            throw new IOException("Cannot verify the public web root for private SRT storage.");
        }
        Path root = Path.of(webRoot).toAbsolutePath().normalize();
        Path realRoot = root.toRealPath();

        Path absolute = requested.toAbsolutePath().normalize();
        Files.createDirectories(absolute);
        Path realDirectory = absolute.toRealPath();
        if (realDirectory.startsWith(realRoot)) {
            throw new IOException("LESSON_UPLOAD_DIR must be outside the public web root.");
        }
        if (!Files.isDirectory(realDirectory) || !Files.isWritable(realDirectory)) {
            throw new IOException("LESSON_UPLOAD_DIR is not a writable directory.");
        }
        return new SrtUploadStorage(realDirectory);
    }

    /** Creates a private staging file using a server-generated name. */
    public Path stage(byte[] contents) throws IOException {
        if (contents == null || contents.length == 0 || contents.length > SrtParser.MAX_FILE_BYTES) {
            throw new IOException("SRT contents are empty or exceed the upload limit.");
        }
        Path stagingFile = directory.resolve(".upload-" + UUID.randomUUID() + ".part");
        Files.write(stagingFile, contents, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        return stagingFile;
    }

    /** Publishes the staged file under a random server-generated UUID name. */
    public Path publish(Path stagingFile, String storedFileName) throws IOException {
        if (!isUuidFileName(storedFileName)) {
            throw new IllegalArgumentException("Invalid server-generated SRT filename.");
        }
        Path staging = stagingFile == null ? null : stagingFile.toAbsolutePath().normalize();
        if (staging == null || !directory.equals(staging.getParent())
                || !staging.getFileName().toString().matches("\\.upload-[0-9a-fA-F-]{36}\\.part")
                || !Files.isRegularFile(staging)) {
            throw new IllegalArgumentException("Invalid SRT staging file.");
        }

        Path destination = directory.resolve(storedFileName).normalize();
        if (!directory.equals(destination.getParent()) || Files.exists(destination)) {
            throw new IllegalArgumentException("Invalid or existing SRT destination.");
        }
        try {
            return Files.move(staging, destination, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException unsupported) {
            return Files.move(staging, destination);
        }
    }

    private static boolean isUuidFileName(String fileName) {
        if (fileName == null || !fileName.matches(
                "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.srt")) {
            return false;
        }
        try {
            return UUID.fromString(fileName.substring(0, 36)).toString()
                    .equalsIgnoreCase(fileName.substring(0, 36));
        } catch (IllegalArgumentException invalidUuid) {
            return false;
        }
    }

    public void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Best-effort cleanup; the application log is handled by the caller if necessary.
        }
    }

    public Path getDirectory() {
        return directory;
    }

    /** Delete only UUID-named source files owned by this store, never a caller-supplied path. */
    public void deleteManaged(String storedFileName) throws IOException {
        // Legacy/demo rows may refer to a source that was never uploaded to this store.
        if (!isUuidFileName(storedFileName)) return;
        Path target = directory.resolve(storedFileName);
        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)
                && (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(target))) {
            throw new IOException("Refusing to remove a non-regular SRT source.");
        }
        Files.deleteIfExists(target);
    }
}
