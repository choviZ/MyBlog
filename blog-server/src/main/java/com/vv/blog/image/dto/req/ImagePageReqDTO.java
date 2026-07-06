package com.vv.blog.image.dto.req;

import lombok.Data;

@Data
public class ImagePageReqDTO {

    private Integer current = 1;

    private Integer size = 20;

    /** all | orphan | used */
    private String filter = "all";

    /** 按 key 子串模糊匹配 */
    private String keyword;
}
