package com.nhi.experiment.ui;

import org.junit.jupiter.api.Test;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;

import java.net.InetAddress;

import static org.junit.jupiter.api.Assertions.*;

/** The UI binds to the loopback address and refuses non-local clients and host names. */
class LoopbackTest {

    @Test
    void serverIsBoundToLoopback() {
        TomcatServletWebServerFactory f = new TomcatServletWebServerFactory();
        f.setAddress(null);
        new NhiUiApplication().loopbackOnly(NhiUiApplication.DEFAULT_PORT).customize(f);
        assertEquals(InetAddress.getLoopbackAddress(), f.getAddress());
        assertTrue(f.getAddress().isLoopbackAddress());
        assertEquals(NhiUiApplication.DEFAULT_PORT, f.getPort());
    }

    @Test
    void filterRules() {
        assertTrue(NhiUiApplication.LoopbackFilter.isLoopback("127.0.0.1"));
        assertTrue(NhiUiApplication.LoopbackFilter.isLoopback("0:0:0:0:0:0:0:1"));
        assertFalse(NhiUiApplication.LoopbackFilter.isLoopback("10.0.0.5"));
        assertFalse(NhiUiApplication.LoopbackFilter.isLoopback(null));
        assertTrue(NhiUiApplication.LoopbackFilter.isLocalHost("localhost:8765"));
        assertTrue(NhiUiApplication.LoopbackFilter.isLocalHost("127.0.0.1"));
        assertTrue(NhiUiApplication.LoopbackFilter.isLocalHost("[::1]:8765"));
        assertFalse(NhiUiApplication.LoopbackFilter.isLocalHost("evil.example:8765"));
        assertFalse(NhiUiApplication.LoopbackFilter.isLocalHost("localhost.evil.example"));
    }

    @Test
    void expertFoldersAreExcluded() {
        assertTrue(SavedRuns.excluded("2026-11-13-expert-agreement-analysis"));
        assertTrue(SavedRuns.excluded("2026-11-14-expert-agreement-v2"));
        assertFalse(SavedRuns.excluded("2026-11-13-coverage-completion"));
    }
}
