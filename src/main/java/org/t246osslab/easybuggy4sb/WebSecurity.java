package org.t246osslab.easybuggy4sb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;

import static org.t246osslab.easybuggy4sb.Config.AUTH_PASS;
import static org.t246osslab.easybuggy4sb.Config.AUTH_USER;

@Configuration
@EnableWebSecurity
public class WebSecurity extends WebSecurityConfigurerAdapter {

    static final String AUTH_PATH = "/v2/authed/**";
    static final String AUTH_PATH_SWAGGER_REGEX = "\\/v2\\/authed\\/.*";

    static final String[] PUBLIC_PATHS = {
            Config.APP_ROOT, Config.APP_ROOT + "/**",
            "/error",
            "/v2/api-docs", "/swagger-resources/**", "/swagger-ui.html", "/webjars/**"
    };

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .authorizeRequests()
                .antMatchers(AUTH_PATH).authenticated()
                // Only the training application pages (which implement their own login flows),
                // the error page and the API documentation are public.
                .antMatchers(PUBLIC_PATHS).permitAll()
                // Default deny: every other endpoint (e.g. /legacy/**, /internal/**) requires authentication.
                .anyRequest().authenticated()
                .and()
                .httpBasic();
    }

    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth
                .inMemoryAuthentication()
                .withUser(AUTH_USER).password(AUTH_PASS)
                .authorities("ROLE_USER")
                .and()
                .passwordEncoder(NoOpPasswordEncoder.getInstance());
    }
}