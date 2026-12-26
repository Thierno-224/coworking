package com.tmb.coworking.room;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RoomImageController {
    private final ImageStorageService images;

    @GetMapping("/uploads/rooms/{name}")
    public ResponseEntity<Resource> image(@PathVariable String name) {
        Resource resource = images.read(name);
        return ResponseEntity.ok().contentType(MediaTypeFactory.getMediaType(name).orElseThrow()).body(resource);
    }
}
