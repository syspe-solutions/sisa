package br.com.sisa.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;

/**
 * Attributes of the session cookie. Spring Session replaces the container's own sessions, so the
 * usual {@code server.servlet.session.cookie.*} properties do not apply to it and the cookie
 * would otherwise go out with the library defaults (name {@code SESSION}, no SameSite).
 */
@Configuration
class SessionCookieConfig {

    @Bean
    CookieSerializer cookieSerializer(@Value("${sisa.security.session-cookie.secure:false}") boolean secure) {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        serializer.setCookieName("SISA_SESSION");
        serializer.setCookiePath("/");
        // JavaScript can never read the session: an XSS bug cannot steal it.
        serializer.setUseHttpOnlyCookie(true);
        // Not sent on cross-site requests (the first line of defence against CSRF).
        serializer.setSameSite("Lax");
        // Set SESSION_COOKIE_SECURE=true when serving over HTTPS so it never travels in clear text.
        serializer.setUseSecureCookie(secure);
        return serializer;
    }
}
