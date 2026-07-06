package com.vv.blog.image.dto.req;

import lombok.Data;

import java.util.List;

@Data
public class ImageBatchReqDTO {

    private List<String> keys;
}
