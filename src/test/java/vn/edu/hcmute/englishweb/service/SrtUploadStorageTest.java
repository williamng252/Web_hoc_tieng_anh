package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SrtUploadStorageTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void cleanupOnlyTouchesManagedRegularFilesAndNeverTraversesOutsideStorage() throws IOException {
        Path webRoot = Files.createDirectories(temporaryDirectory.resolve("public-cleanup"));
        SrtUploadStorage storage = SrtUploadStorage.forDirectory(temporaryDirectory.resolve("private-cleanup"), webRoot.toString());
        Path outside = Files.writeString(temporaryDirectory.resolve("keep.srt"), "Keep this file");
        storage.deleteManaged("../keep.srt");
        assertTrue(Files.exists(outside));
        String name = UUID.randomUUID() + ".srt";
        Path managed = storage.publish(storage.stage(new byte[] {1}), name);
        storage.deleteManaged(name);
        assertFalse(Files.exists(managed));
        Files.createDirectory(managed);
        assertThrows(IOException.class, () -> storage.deleteManaged(name));
    }

    @Test
    void refusesUploadDirectoriesInsidePublicWebRoot() throws IOException {
        Path webRoot = Files.createDirectories(temporaryDirectory.resolve("public"));
        assertThrows(IOException.class, () -> SrtUploadStorage.forDirectory(
                webRoot.resolve("uploads"), webRoot.toString()));
    }

    @Test
    void stagesAndPublishesUsingServerGeneratedFilenameOutsideWebRoot() throws IOException {
        Path webRoot = Files.createDirectories(temporaryDirectory.resolve("public"));
        Path privateDirectory = temporaryDirectory.resolve("private-uploads");
        SrtUploadStorage storage = SrtUploadStorage.forDirectory(privateDirectory, webRoot.toString());
        byte[] contents = "SRT private test".getBytes(java.nio.charset.StandardCharsets.UTF_8);

        Path staging = storage.stage(contents);
        String fileName = UUID.randomUUID() + ".srt";
        Path published = storage.publish(staging, fileName);

        assertFalse(Files.exists(staging));
        assertTrue(published.startsWith(storage.getDirectory()));
        assertFalse(published.startsWith(webRoot));
        assertArrayEquals(contents, Files.readAllBytes(published));
        assertThrows(IllegalArgumentException.class, () -> storage.publish(
                published, "../public/test.srt"));
    }
}
