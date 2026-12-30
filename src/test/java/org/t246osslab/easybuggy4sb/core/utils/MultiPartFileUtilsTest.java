package org.t246osslab.easybuggy4sb.core.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.mock.web.MockMultipartFile;

public class MultiPartFileUtilsTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void writesFileInsideSaveDirectory() throws IOException {
        File saveDir = tmp.newFolder("upload");
        byte[] content = "hello".getBytes();
        MockMultipartFile part = new MockMultipartFile("file", "a.png", "image/png", content);

        boolean existed = MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, "a.png");

        assertFalse(existed);
        assertArrayEquals(content, Files.readAllBytes(new File(saveDir, "a.png").toPath()));
    }

    @Test
    public void rejectsParentDirectoryTraversal() throws IOException {
        File saveDir = tmp.newFolder("upload");
        MockMultipartFile part = new MockMultipartFile("file", "evil.png", "image/png", "x".getBytes());

        try {
            MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, ".." + File.separator + "evil.png");
            fail("Path traversal must be rejected");
        } catch (IOException expected) {
            // expected
        }
        assertFalse(new File(tmp.getRoot(), "evil.png").exists());
    }

    @Test
    public void rejectsAbsolutePathFileName() throws IOException {
        File saveDir = tmp.newFolder("upload");
        File outside = new File(tmp.getRoot(), "outside.png");
        MockMultipartFile part = new MockMultipartFile("file", "outside.png", "image/png", "x".getBytes());

        try {
            MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, outside.getAbsolutePath());
            fail("Absolute path must be rejected");
        } catch (IOException expected) {
            // expected
        }
        assertFalse(outside.exists());
    }

    @Test
    public void rejectsFileNameResolvingToSaveDirectoryItself() throws IOException {
        File saveDir = tmp.newFolder("upload");
        MockMultipartFile part = new MockMultipartFile("file", ".", "image/png", "x".getBytes());

        try {
            MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, ".");
            fail("Writing to the directory itself must be rejected");
        } catch (IOException expected) {
            assertTrue(saveDir.isDirectory());
        }
    }
}
