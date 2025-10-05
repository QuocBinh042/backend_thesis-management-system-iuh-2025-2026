package vn.iuh.fit.file.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.ReactiveAuditorAware;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;

import io.r2dbc.postgresql.PostgresqlConnectionConfiguration;
import io.r2dbc.postgresql.PostgresqlConnectionFactory;
import io.r2dbc.postgresql.client.SSLMode;
import io.r2dbc.postgresql.codec.EnumCodec;
import io.r2dbc.spi.ConnectionFactory;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.enums.EntityStatus;

@Configuration
@EnableR2dbcAuditing
public class R2dbcConfig {

        public ReactiveAuditorAware<String> auditorProvider() {
                return () -> ReactiveSecurityContextHolder.getContext()
                                .map(ctx -> ctx.getAuthentication().getName())
                                .switchIfEmpty(Mono.just("system"));
        }

        @Bean
        public ConnectionFactory connectionFactory() {
                return new PostgresqlConnectionFactory(
                                PostgresqlConnectionConfiguration.builder()
                                                .addHost("pg-270312ad-hoangkinboy-0de3.l.aivencloud.com", 20478)
                                                .database("file_db_dev")
                                                .username("avnadmin")
                                                .password("AVNS_mUjel1pVfqOs02lj7do")
                                                .sslMode(SSLMode.REQUIRE)
                                                .codecRegistrar(EnumCodec.builder()
                                                                .withEnum("status", EntityStatus.class)
                                                                .build())
                                                .build());
        }
}
