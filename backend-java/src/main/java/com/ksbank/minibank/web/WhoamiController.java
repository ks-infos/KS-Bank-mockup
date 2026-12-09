package com.ksbank.minibank.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * ヘッダー認証で確定したログインユーザー ID を画面に返す（上部の「ログイン中: <ID>」表示用）。
 * AUTH_HEADER_MODE=off のときは属性が無く uid は空文字 → 画面はバナーを出さない。
 */
@RestController
public class WhoamiController {

    @GetMapping("/api/whoami")
    public Map<String, String> whoami(HttpServletRequest req) {
        Object uid = req.getAttribute("ksbank.uid");
        return Map.of("uid", uid == null ? "" : uid.toString());
    }
}
