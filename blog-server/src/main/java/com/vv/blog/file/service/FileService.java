package com.vv.blog.file.service;

import com.vv.blog.file.dto.resp.FileUploadRespDTO;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    FileUploadRespDTO upload(MultipartFile file);
}
