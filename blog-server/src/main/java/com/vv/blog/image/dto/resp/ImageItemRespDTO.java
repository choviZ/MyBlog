package com.vv.blog.image.dto.resp;

import lombok.Data;

@Data
public class ImageItemRespDTO {

    private String key;

    private String url;

    private Long size;

    private String contentType;

    private String lastModified;

    private Boolean referenced;
}
