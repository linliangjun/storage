package cn.linliangjun.storage;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.testcontainers.containers.MySQLContainer;

/**
 * 测试配置
 *
 * @author linliangjun
 * @since 2025/11/10
 */
@Configuration
public class StorageTestConfiguration {

    @Bean
    @ServiceConnection
    public MySQLContainer<?> mySQLContainer() {
        return new MySQLContainer<>("mysql:8.4.4");
    }
}
