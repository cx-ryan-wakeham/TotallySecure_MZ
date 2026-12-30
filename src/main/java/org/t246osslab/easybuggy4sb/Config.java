package org.t246osslab.easybuggy4sb;

public class Config {
    public static final String APP_ROOT = "/eb/v1";
    public static final String TEMPLATE_PREFIX = "eb/v1/";
    // Credentials are supplied via the environment; no default credentials are shipped in the code.
    // If not set (null), no basic-auth account is registered (see WebSecurity).
    public static final String AUTH_USER = System.getenv("EASYBUGGY_AUTH_USER");
    public static final String AUTH_PASS = System.getenv("EASYBUGGY_AUTH_PASS");
}
