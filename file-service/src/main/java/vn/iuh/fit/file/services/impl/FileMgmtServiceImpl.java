package vn.iuh.fit.file.services.impl;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import vn.iuh.fit.file.configurations.InputStreamCollector;
import vn.iuh.fit.file.domain.FileMgmt;
import vn.iuh.fit.file.domain.response.FileResponseDto;
import vn.iuh.fit.file.mapper.FileMgmtMapper;
import vn.iuh.fit.file.repositories.FileRepository;
import vn.iuh.fit.file.services.FileMgmtService;
import vn.iuh.fit.file.utils.SafeParse;

import java.io.*;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileMgmtServiceImpl.java
 * @date 6/12/2025 11:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RequiredArgsConstructor
@Slf4j
@Service
public class FileMgmtServiceImpl implements FileMgmtService {
    private final MinioClient minioClient;
    private final FileRepository repo;
    private final FileMgmtMapper fileMgmtMapper;
    private final SafeParse safeParse;

    @Value("${minio.access.endpoint}")
    private String minioUrl;

    @Value("${minio.bucket}")
    private String bucketName;


    @Override
    public Mono<FileResponseDto> putObject(FilePart file, String folder, String type) {
        return file.content()
                .subscribeOn(Schedulers.boundedElastic())
                .reduce(new InputStreamCollector(),
                        (collector, dataBuffer) -> collector.collectInputStream(dataBuffer.asInputStream()))
                .flatMap(inputStreamCollector ->
                                ReactiveSecurityContextHolder.getContext()
                                        .map(SecurityContext::getAuthentication)
                                        .cast(JwtAuthenticationToken.class)
                                        .map(jwtAuth -> {
                                            Map<String, Object> claims = jwtAuth.getToken().getClaims();
                                            String uploadedBy = (String) claims.get("sub"); // hoặc "preferred_username", "email", "user_id" tùy claim
                                            log.info("Uploaded by: {}", uploadedBy);
                                            long startMillis = System.currentTimeMillis();

                                            try {
                                                InputStream inputStream = inputStreamCollector.getStream();

                                                String originalFileName = file.filename();
                                                String fileExtension = Optional.ofNullable(originalFileName)
                                                        .filter(f -> f.contains("."))
                                                        .map(f -> f.substring(originalFileName.lastIndexOf(".")))
                                                        .orElse("");

                                                String uuid = UUID.randomUUID().toString();
                                                String storedFileName = uuid + fileExtension;
                                                String objectPath = folder + "/" + storedFileName;

                                                PutObjectArgs args = PutObjectArgs.builder()
                                                        .bucket(bucketName)
                                                        .object(objectPath)
                                                        .contentType(file.headers().getContentType().toString())
                                                        .stream(inputStreamCollector.getStream(), inputStreamCollector.getStream().available(), -1)
                                                        .build();

                                                minioClient.putObject(args);

                                                log.info("upload file execution time {} ms", System.currentTimeMillis() - startMillis);

                                                if ("student".equalsIgnoreCase(type)) {
                                                    log.info("File uploaded by student: {}", originalFileName);
                                                    inputStream.mark(10 * 1024 * 1024);
                                                    safeParse.validateExcelContainsOnlyText(inputStream);
                                                    inputStream.reset();
                                                    importUsersFromExcel(inputStream);
                                                }

                                                log.info("File uploaded by object: {}", objectPath);

                                                FileMgmt fileEntity = FileMgmt.builder()
                                                        .originalFileName(originalFileName)
                                                        .storedFileName(storedFileName)
                                                        .size(inputStreamCollector.getSize())
                                                        .contentType(file.headers().getContentType().toString())
                                                        .url(String.format("%s/%s/%s", minioUrl, bucketName, objectPath))
                                                        .uploadedAt(Instant.now())
                                                        .bucket(bucketName)
                                                        .folder(folder)
                                                        .id(uuid)
                                                        .type(type)
//                                                .uploadedBy(uploadedBy) // 👈 THÊM DÒNG NÀY
                                                        .build();

                                                repo.save(fileEntity).subscribe();

                                                return fileMgmtMapper.toResponseDto(fileEntity);

                                            } catch (Exception e) {
                                                throw new RuntimeException(e);
                                            }
                                        })
                );

    }

    public Mono<InputStreamResource> download(String name) {
        return Mono.fromCallable(() -> {
            InputStream response = minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(name).build());
            return new InputStreamResource(response);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    public void importUsersFromExcel(InputStream inputStream) {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;

                String maHocVien = formatter.formatCellValue(row.getCell(0));
                String hoTen = formatter.formatCellValue(row.getCell(1));
                String ngaySinhStr = formatter.formatCellValue(row.getCell(2));
                String gioiTinhStr = formatter.formatCellValue(row.getCell(3));
                String email = formatter.formatCellValue(row.getCell(4));
                log.info("maHocVien: {}", maHocVien);
                log.info("hoTen: {}", hoTen);
                log.info("ngaySinhStr: {}", ngaySinhStr);
                log.info("gioiTinhStr: {}", gioiTinhStr);
                log.info("email: {}", email);
            }

        } catch (IOException e) {
            log.error("Error processing Excel file", e);
        }
    }


}
