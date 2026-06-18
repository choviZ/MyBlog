package com.vv.blog.file.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.vv.blog.file.dto.resp.FileUploadRespDTO;
import com.vv.blog.file.service.FileService;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @SaCheckLogin
    @PostMapping("/api/files/upload")
    public Result<FileUploadRespDTO> upload(@RequestParam("file") MultipartFile file) {
        return Results.success(fileService.upload(file));
    }
}
