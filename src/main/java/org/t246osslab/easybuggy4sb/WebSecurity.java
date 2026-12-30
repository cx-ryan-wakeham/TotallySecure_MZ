package org.t246osslab.easybuggy4sb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.annotation.authentication.configurers.provisioning.InMemoryUserDetailsManagerConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class WebSecurity extends WebSecurityConfigurerAdapter {

    static final String AUTH_PATH = "/v2/authed/**";
    static final String AUTH_PATH_SWAGGER_REGEX = "\\/v2\\/authed\\/.*";

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .authorizeRequests()
                .antMatchers(AUTH_PATH).authenticated()
                .anyRequest().permitAll()
                .and()
                .httpBasic();
    }

    /**
     * Credentials are supplied externally (e.g. the EASYBUGGY_AUTH_USER and EASYBUGGY_AUTH_PASS
     * environment variables or the easybuggy.auth.user / easybuggy.auth.pass properties).
     * When they are not configured, no account is registered and the protected paths stay locked.
     */
    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth,
                                @Value("${easybuggy.auth.user:}") String authUser,
                                @Value("${easybuggy.auth.pass:}") String authPass) throws Exception {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        InMemoryUserDetailsManagerConfigurer<AuthenticationManagerBuilder> users = auth
                .inMemoryAuthentication()
                .passwordEncoder(encoder);
        if (!authUser.isEmpty() && !authPass.isEmpty()) {
            users.withUser(authUser).password(encoder.encode(authPass)).authorities("ROLE_USER");
        }
    }
}