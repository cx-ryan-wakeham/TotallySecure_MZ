package org.t246osslab.easybuggy4sb.core.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
        File saveDir = tmp.newFolder("uploads");
        MockMultipartFile part = new MockMultipartFile("file", "a.txt", "text/plain",
                "hello".getBytes(StandardCharsets.UTF_8));

        MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, "a.txt");

        File written = new File(saveDir, "a.txt");
        assertTrue(written.exists());
        assertEquals("hello", new String(Files.readAllBytes(written.toPath()), StandardCharsets.UTF_8));
    }

    @Test(expected = IOException.class)
    public void rejectsParentDirectoryTraversal() throws IOException {
        File saveDir = tmp.newFolder("uploads");
        MockMultipartFile part = new MockMultipartFile("file", "evil.txt", "text/plain",
                "x".getBytes(StandardCharsets.UTF_8));
        try {
            MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, "../evil.txt");
        } finally {
            assertFalse(new File(tmp.getRoot(), "evil.txt").exists());
        }
    }

    @Test(expected = IOException.class)
    public void rejectsAbsolutePathFileName() throws IOException {
        File saveDir = tmp.newFolder("uploads");
        File outside = new File(tmp.getRoot(), "abs.txt");
        MockMultipartFile part = new MockMultipartFile("file", "abs.txt", "text/plain",
                "x".getBytes(StandardCharsets.UTF_8));
        try {
            MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, outside.getAbsolutePath());
        } finally {
            assertFalse(outside.exists());
        }
    }
}
