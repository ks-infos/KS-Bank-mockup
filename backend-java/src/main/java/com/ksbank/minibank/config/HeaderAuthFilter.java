package com.ksbank.minibank.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * ポータル SSO のヘッダー認証を模した擬似フィルタ（ModernizePro Compare Web ツール検証用）。
 * AUTH_HEADER_MODE=on のとき、全リクエスト（HTML・静的ファイル・API）で認証ヘッダーを確認する。
 * ヘッダーが無い/空なら 401。あればその値をログインユーザー ID として扱い req 属性に載せる。
 * 既定は off。off のときは従来どおりヘッダー無しでも通す（既存シナリオを変えない）。
 */
@Component
public class HeaderAuthFilter extends OncePerRequestFilter {

    private final boolean enabled;
    private final String headerName;

    public HeaderAuthFilter(
            @Value("${auth.header.mode:off}") String mode,
            @Value("${auth.header.name:UID}") String headerName) {
        this.enabled = "on".equalsIgnoreCase(mode.trim());
        this.headerName = headerName.trim();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        if (!enabled) {
            chain.doFilter(req, res);
            return;
        }
        String uid = req.getHeader(headerName);
        if (uid == null || uid.isBlank()) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("text/plain; charset=UTF-8");
            res.getWriter().write("認証ヘッダー " + headerName + " がありません。SSO 経由でアクセスしてください。");
            return;
        }
        // ログインユーザー ID。/api/whoami が画面表示用に読む。
        req.setAttribute("ksbank.uid", uid.trim());
        chain.doFilter(req, res);
    }
}
