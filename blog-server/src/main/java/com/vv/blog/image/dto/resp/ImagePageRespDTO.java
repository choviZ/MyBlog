package com.vv.blog.image.dto.resp;

import lombok.Data;

import java.util.List;

@Data
public class ImagePageRespDTO {

    private List<ImageItemRespDTO> records;

    private Long total;
}
