package com.nhi.experiment.ui;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Local web UI for running and viewing the NHI experiments (tooling only).
 *
 * <p>The UI calls the existing runners ({@code CoverageCompletionRunner}, {@code ThreeModelRunner}) unchanged; it adds no
 * model rule, parameter or default. Everything it shows is verification of the implementation and description of model
 * behaviour on the synthetic development scenarios S01-S30, not validation.
 *
 * <p>Deliberately not annotated with {@code @SpringBootApplication}: the existing {@code NhiExperimentApplication} stays
 * the single Spring Boot main class, and every bean of this package is switched off unless {@code nhi.ui.enabled=true}
 * (set only by {@link #main}). The server is always bound to the loopback address.
 *
 * <pre>./run-ui.sh   then open http://127.0.0.1:8770/</pre>
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(basePackageClasses = NhiUiApplication.class)
@ConditionalOnProperty(name = "nhi.ui.enabled", havingValue = "true")
public class NhiUiApplication {

    public static final int DEFAULT_PORT = 8770;
    /** Page assets live outside classpath:/static so the existing application does not serve them. */
    public static final String STATIC_LOCATION = "classpath:/nhi-ui/static/";

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(NhiUiApplication.class);
        Map<String, Object> defaults = new HashMap<>();
        defaults.put("nhi.ui.enabled", "true");
        defaults.put("spring.web.resources.static-locations", STATIC_LOCATION);
        app.setDefaultProperties(defaults);
        // nhi.ui.enabled must be visible to the condition on this class: pass it as a command-line property too.
        String[] withFlag = new String[args.length + 1];
        System.arraycopy(args, 0, withFlag, 0, args.length);
        withFlag[args.length] = "--nhi.ui.enabled=true";
        app.run(withFlag);
    }

    /** Binds the embedded server to 127.0.0.1 regardless of any other property (local use only). */
    @Bean
    WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> loopbackOnly(@Value("${nhi.ui.port:" + DEFAULT_PORT + "}") int port) {
        return factory -> {
            factory.setAddress(InetAddress.getLoopbackAddress());
            factory.setPort(port);
        };
    }

    /** Defence in depth: refuse requests that do not come from loopback or do not name a local host (DNS rebinding). */
    @Bean
    OncePerRequestFilter loopbackFilter() {
        return new LoopbackFilter();
    }

    static final class LoopbackFilter extends OncePerRequestFilter {
        private static final Set<String> HOSTS = Set.of("localhost", "127.0.0.1", "[::1]");

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            if (!isLoopback(req.getRemoteAddr()) || !isLocalHost(req.getHeader("Host"))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "local use only");
                return;
            }
            chain.doFilter(req, res);
        }

        static boolean isLoopback(String addr) {
            if (addr == null) return false;
            return addr.equals("127.0.0.1") || addr.equals("::1") || addr.equals("0:0:0:0:0:0:0:1") || addr.startsWith("127.");
        }

        static boolean isLocalHost(String host) {
            if (host == null) return true; // HTTP/1.0 without Host: the remote address check above still applies
            String h = host.toLowerCase(Locale.ROOT);
            if (h.startsWith("[")) {
                int end = h.indexOf(']');
                h = end < 0 ? h : h.substring(0, end + 1);
            } else if (h.contains(":")) {
                h = h.substring(0, h.indexOf(':'));
            }
            return HOSTS.contains(h);
        }
    }
}
