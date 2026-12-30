package org.t246osslab.easybuggy4sb;

public class Config {
    public static final String APP_ROOT = "/eb/v1";
    public static final String TEMPLATE_PREFIX = "eb/v1/";
    public static final String AUTH_USER = "user1";
    // The password is supplied via the EASYBUGGY_AUTH_PASS environment variable.
    // If it is not set, a random one-time password is generated so no usable default exists.
    public static final String AUTH_PASS = System.getenv("EASYBUGGY_AUTH_PASS") != null
            && !System.getenv("EASYBUGGY_AUTH_PASS").isEmpty()
                    ? System.getenv("EASYBUGGY_AUTH_PASS")
                    : java.util.UUID.randomUUID().toString();
}
