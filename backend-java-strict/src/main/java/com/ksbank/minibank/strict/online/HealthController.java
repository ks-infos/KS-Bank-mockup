package com.ksbank.minibank.strict.online;

import java.sql.Connection;
import java.sql.Statement;
import javax.sql.DataSource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 스캐폴딩/배포 확인용 헬스체크. 스프링이 관리하는 커넥션 풀로 간단히 접속 확인만 한다. */
@RestController
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping(value = "/api/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public String health() {
        boolean dbUp = true;
        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("SELECT 1");
        } catch (Exception e) {
            dbUp = false;
        }
        return "{\"ok\":true,\"service\":\"minibank-backend-strict\",\"db\":\"" + (dbUp ? "up" : "down") + "\"}";
    }
}
