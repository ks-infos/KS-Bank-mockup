package com.ksbank.minibank.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/** ヘッダー認証フィルタの分岐検証（DB 不要の単体テスト）。 */
class HeaderAuthFilterTest {

    private HttpServletRequest req = mock(HttpServletRequest.class);
    private HttpServletResponse res = mock(HttpServletResponse.class);
    private FilterChain chain = mock(FilterChain.class);

    @Test
    void offMode_passesWithoutHeader() throws Exception {
        new HeaderAuthFilter("off", "UID").doFilter(req, res, chain);
        verify(chain).doFilter(req, res);
        verify(res, never()).setStatus(anyInt());
    }

    @Test
    void onMode_missingHeader_returns401() throws Exception {
        StringWriter body = new StringWriter();
        when(res.getWriter()).thenReturn(new PrintWriter(body));
        when(req.getHeader("UID")).thenReturn(null);

        new HeaderAuthFilter("on", "UID").doFilter(req, res, chain);

        verify(res).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(chain, never()).doFilter(any(), any());
        assertThat(body.toString()).contains("UID");
    }

    @Test
    void onMode_blankHeader_returns401() throws Exception {
        when(res.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
        when(req.getHeader("UID")).thenReturn("   ");

        new HeaderAuthFilter("on", "UID").doFilter(req, res, chain);

        verify(res).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void onMode_withHeader_passesAndSetsUid() throws Exception {
        when(req.getHeader("UID")).thenReturn("testuser");

        new HeaderAuthFilter("on", "UID").doFilter(req, res, chain);

        verify(chain).doFilter(req, res);
        verify(req).setAttribute("ksbank.uid", "testuser");
        verify(res, never()).setStatus(anyInt());
    }

    @Test
    void onMode_customHeaderName() throws Exception {
        when(req.getHeader("HTTP_UID")).thenReturn("alice");

        new HeaderAuthFilter("on", "HTTP_UID").doFilter(req, res, chain);

        verify(chain).doFilter(req, res);
        verify(req).setAttribute("ksbank.uid", "alice");
    }
}
