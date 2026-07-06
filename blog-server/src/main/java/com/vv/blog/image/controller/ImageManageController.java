package com.vv.blog.image.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.vv.blog.image.dto.req.ImageBatchReqDTO;
import com.vv.blog.image.dto.req.ImagePageReqDTO;
import com.vv.blog.image.dto.resp.ImagePageRespDTO;
import com.vv.blog.image.service.ImageManageService;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ImageManageController {

    private final ImageManageService imageManageService;

    @SaCheckLogin
    @GetMapping("/api/admin/images")
    public Result<ImagePageRespDTO> page(@ModelAttribute ImagePageReqDTO req) {
        return Results.success(imageManageService.pageImages(req));
    }

    @SaCheckLogin
    @DeleteMapping("/api/admin/images")
    public Result<Void> delete(@RequestParam("key") String key) {
        imageManageService.deleteImage(key);
        return Results.success();
    }

    @SaCheckLogin
    @DeleteMapping("/api/admin/images/batch")
    public Result<Void> deleteBatch(@RequestBody ImageBatchReqDTO req) {
        imageManageService.deleteImages(req.getKeys());
        return Results.success();
    }

    @SaCheckLogin
    @GetMapping("/api/admin/images/download")
    public ResponseEntity<StreamingResponseBody> download(@RequestParam("key") String key) {
        return imageManageService.downloadImage(key);
    }

    @SaCheckLogin
    @PostMapping("/api/admin/images/download-zip")
    public ResponseEntity<StreamingResponseBody> downloadZip(@RequestBody ImageBatchReqDTO req) {
        return imageManageService.downloadImagesAsZip(req.getKeys() == null ? List.of() : req.getKeys());
    }
}
