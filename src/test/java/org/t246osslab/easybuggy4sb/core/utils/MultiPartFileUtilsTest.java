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
    public void writesFileWithPlainNameInsideSaveDir() throws IOException {
        File saveDir = tmp.newFolder("upload");
        byte[] content = "hello".getBytes("UTF-8");
        MockMultipartFile part = new MockMultipartFile("file", "a.txt", "text/plain", content);

        boolean isConverted = MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, "a.txt");

        assertFalse(isConverted);
        assertArrayEquals(content, Files.readAllBytes(new File(saveDir, "a.txt").toPath()));
    }

    @Test
    public void rejectsParentDirectoryTraversal() throws IOException {
        File saveDir = tmp.newFolder("upload");
        MockMultipartFile part = new MockMultipartFile("file", "x", "text/plain", "evil".getBytes("UTF-8"));

        try {
            MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, "../evil.txt");
            fail("Path traversal must be rejected");
        } catch (IOException expected) {
            // expected
        }
        assertFalse(new File(tmp.getRoot(), "evil.txt").exists());
    }

    @Test
    public void rejectsAbsolutePathAndNestedPath() throws IOException {
        File saveDir = tmp.newFolder("upload");
        MockMultipartFile part = new MockMultipartFile("file", "x", "text/plain", "evil".getBytes("UTF-8"));
        File outside = new File(tmp.getRoot(), "abs.txt");

        String[] badNames = { outside.getAbsolutePath(), "sub/dir.txt", "a/../../abs.txt" };
        for (String name : badNames) {
            try {
                MultiPartFileUtils.writeFile(saveDir.getAbsolutePath(), part, name);
                fail("Must reject: " + name);
            } catch (IOException expected) {
                // expected
            }
        }
        assertFalse(outside.exists());
        assertTrue(saveDir.list().length == 0);
    }
}
