package es.ugr.dss.dssshop;

import static org.junit.Assert.*;
import org.junit.Test;

public class AdminSessionTest {

    @Test
    public void testLogin() {
        AdminSession.logout();

        AdminSession.login("Basic dXNlcjpwYXNz");

        assertTrue(AdminSession.isLoggedIn());
        assertEquals("Basic dXNlcjpwYXNz",
                AdminSession.getAuthorization());
    }

    @Test
    public void testLogout() {
        AdminSession.login("Basic dXNlcjpwYXNz");

        AdminSession.logout();

        assertFalse(AdminSession.isLoggedIn());
        assertNull(AdminSession.getAuthorization());
    }

    @Test
    public void testInitialSessionIsEmpty() {
        AdminSession.logout();

        assertFalse(AdminSession.isLoggedIn());
        assertNull(AdminSession.getAuthorization());
    }
}
