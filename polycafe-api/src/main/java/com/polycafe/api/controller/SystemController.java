package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/v1/system")
@CrossOrigin(origins = "*") // Chấp nhận gọi từ VueJS
public class SystemController {

    @GetMapping("/ping")
    public ResponseEntity<ApiResponse<String>> pingSystem() {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("PolyCafe API is up and running!")
                .data("System Time: " + System.currentTimeMillis())
                .build()
        );
    }
}
