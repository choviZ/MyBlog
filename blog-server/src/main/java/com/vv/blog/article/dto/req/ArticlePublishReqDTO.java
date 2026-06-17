package com.vv.blog.article.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ArticlePublishReqDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题不能超过 200 字")
    private String title;

    @Size(max = 500, message = "摘要不能超过 500 字")
    private String summary;

    @NotBlank(message = "正文不能为空")
    private String content;

    @Size(max = 500, message = "封面 URL 不能超过 500 字")
    private String coverUrl;

    @NotNull(message = "请选择分类")
    private Long categoryId;

    /**
     * 0 草稿，1 已发布；不传默认按已发布
     */
    private Integer status;
}
