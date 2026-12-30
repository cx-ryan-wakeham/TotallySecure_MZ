package org.t246osslab.easybuggy4sb.core.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.mock.web.MockMultipartFile;

public class MultiPartFileUtilsTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void writesUploadedContentVerbatim() throws IOException {
        byte[] content = "<script>alert(1)</script>".getBytes("UTF-8");
        MockMultipartFile part = new MockMultipartFile("file", "a.txt", "text/plain", content);

        boolean isConverted = MultiPartFileUtils.writeFile(tmp.getRoot().getAbsolutePath(), part, "a.txt");

        assertFalse(isConverted);
        assertArrayEquals(content, Files.readAllBytes(new File(tmp.getRoot(), "a.txt").toPath()));
    }

    @Test
    public void writesContentLargerThanOneBuffer() throws IOException {
        byte[] content = new byte[10000];
        Arrays.fill(content, (byte) 'x');
        MockMultipartFile part = new MockMultipartFile("file", "big.bin", "application/octet-stream", content);

        MultiPartFileUtils.writeFile(tmp.getRoot().getAbsolutePath(), part, "big.bin");

        assertArrayEquals(content, Files.readAllBytes(new File(tmp.getRoot(), "big.bin").toPath()));
    }

    @Test
    public void returnsTrueWhenTargetCannotBeOpened() throws IOException {
        MockMultipartFile part = new MockMultipartFile("file", "x.txt", "text/plain", "data".getBytes("UTF-8"));

        // Target directory does not exist -> FileNotFoundException is handled
        boolean isConverted = MultiPartFileUtils.writeFile(
                new File(tmp.getRoot(), "missing").getAbsolutePath(), part, "x.txt");

        assertTrue(isConverted);
    }
}
