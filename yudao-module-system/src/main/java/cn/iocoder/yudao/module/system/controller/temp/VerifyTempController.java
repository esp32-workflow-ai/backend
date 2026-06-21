package cn.iocoder.yudao.module.system.controller.temp;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.io.File;
import java.util.concurrent.TimeUnit;

@RestController
public class VerifyTempController {

    @GetMapping("/temp/{fileName:.+}")
    @PermitAll
    public ResponseEntity<Resource> getTempImage(@PathVariable String fileName) {
        if (fileName.contains("/") || fileName.contains("\\")) {
            return ResponseEntity.badRequest().build();
        }
        File file = new File("temp", fileName);
        if (!file.exists() || !file.isFile()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES))
                .body(new FileSystemResource(file));
    }

}
