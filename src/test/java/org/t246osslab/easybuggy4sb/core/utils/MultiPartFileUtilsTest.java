package org.t246osslab.easybuggy4sb.core.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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
        byte[] content = "hello".getBytes("UTF-8");
        MockMultipartFile part = new MockMultipartFile("file", "a.txt", "text/plain", content);

        MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, "a.txt");

        assertArrayEquals(content, Files.readAllBytes(new File(saveDir, "a.txt").toPath()));
    }

    @Test(expected = IOException.class)
    public void rejectsRelativeTraversal() throws IOException {
        File saveDir = tmp.newFolder("upload");
        MockMultipartFile part = new MockMultipartFile("file", "x", "text/plain", "x".getBytes("UTF-8"));

        try {
            MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, "../evil.txt");
        } finally {
            assertFalse(new File(tmp.getRoot(), "evil.txt").exists());
        }
    }

    @Test
    public void rejectsNestedTraversal() throws IOException {
        File saveDir = tmp.newFolder("upload");
        MockMultipartFile part = new MockMultipartFile("file", "x", "text/plain", "x".getBytes("UTF-8"));

        boolean rejected = false;
        try {
            MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, "sub/../../evil.txt");
        } catch (IOException e) {
            rejected = true;
        }
        assertTrue(rejected);
        assertFalse(new File(tmp.getRoot(), "evil.txt").exists());
    }
}
