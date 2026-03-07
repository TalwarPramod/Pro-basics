package com.utility.service;

import org.springframework.web.multipart.MultipartFile;

public interface UtilityService {
    
    String handleFileUpload(MultipartFile file, String sheet);
    
    String handleSendMail(MultipartFile file1, MultipartFile file2, String mailSubject, String mailBody);
}
