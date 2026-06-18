package com.vv.blog.file.dto.resp;

import lombok.Data;

@Data
public class FileUploadRespDTO {

    private String url;

    private String key;

    private Long size;

    private String contentType;
}
