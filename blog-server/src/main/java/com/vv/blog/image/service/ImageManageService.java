package com.vv.blog.image.service;

import com.vv.blog.image.dto.req.ImagePageReqDTO;
import com.vv.blog.image.dto.resp.ImagePageRespDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.util.List;

public interface ImageManageService {

    ImagePageRespDTO pageImages(ImagePageReqDTO req);

    void deleteImage(String key);

    void deleteImages(List<String> keys);

    ResponseEntity<StreamingResponseBody> downloadImage(String key);

    ResponseEntity<StreamingResponseBody> downloadImagesAsZip(List<String> keys);
}
