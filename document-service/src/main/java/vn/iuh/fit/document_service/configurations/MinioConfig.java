package vn.iuh.fit.document_service.configurations;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.minio.MinioClient;
import okhttp3.OkHttpClient;

@Configuration
public class MinioConfig {
    @Value("${minio.access.endpoint}")
    private String endpoint;
    @Value("${minio.access.name}")
    private String accessKey;
    @Value("${minio.access.secret}")
    private String secretKey;

    @Bean
    public MinioClient generateMinioClient() {
        try {

            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.MINUTES)
                    .writeTimeout(10, TimeUnit.MINUTES)
                    .readTimeout(30, TimeUnit.MINUTES)
                    .build();

            return MinioClient.builder()
                    .endpoint(endpoint)
                    .httpClient(httpClient)
                    .credentials(accessKey, secretKey)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
