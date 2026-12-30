package org.t246osslab.easybuggy4sb.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

import java.io.IOException;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CxControllerTest {

    private final CxController controller = new CxController();

    private void assertRejected(String cmd) throws IOException {
        try {
            controller.runCommand(cmd);
            fail("Command should have been rejected: " + cmd);
        } catch (ResponseStatusException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        }
    }

    @Test
    public void allowedCommandIsExecuted() throws IOException {
        String result = controller.runCommand("whoami");
        assertFalse(result.isEmpty());
    }

    @Test
    public void shellMetacharactersAreRejected() throws IOException {
        assertRejected("whoami; id");
        assertRejected("whoami && id");
        assertRejected("whoami | cat /etc/passwd");
        assertRejected("$(id)");
        assertRejected("`id`");
    }

    @Test
    public void arbitraryCommandsAreRejected() throws IOException {
        assertRejected("id");
        assertRejected("cat /etc/passwd");
        assertRejected("/bin/sh -c id");
        assertRejected("");
    }

    @Test
    public void caseVariantsAreRejected() throws IOException {
        assertRejected("WHOAMI");
    }
}
