package com.utility.controller;

import com.utility.service.UtilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class FileController {

    private final UtilityService utilityService;

    @PostMapping("/fileupload")
    public ResponseEntity<String> fileUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "sheet", defaultValue = "all") String sheet) {
        return ResponseEntity.ok(utilityService.handleFileUpload(file, sheet));
    }

    @PostMapping("/sendmail")
    public ResponseEntity<String> sendMail(
            @RequestParam("file1") MultipartFile file1,
            @RequestParam("file2") MultipartFile file2,
            @RequestParam("mailSubject") String mailSubject,
            @RequestParam("mailBody") String mailBody) {
        return ResponseEntity.ok(utilityService.handleSendMail(file1, file2, mailSubject, mailBody));
    }
}
