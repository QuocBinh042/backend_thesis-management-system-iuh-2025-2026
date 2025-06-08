package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.Named;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class DateTimeMapper {
    @Named("instantToLocalDateTime")
    public static LocalDateTime map(Instant value) {
        return value == null ? null : LocalDateTime.ofInstant(value, ZoneId.systemDefault());
    }

    @Named("localDateTimeToInstant")
    public static Instant map(LocalDateTime value) {
        return value == null ? null : value.atZone(ZoneId.systemDefault()).toInstant();
    }
} 