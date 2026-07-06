package com.vv.blog.comment.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentCreateReqDTO {

    @NotBlank(message = "内容不能为空")
    @Size(max = 2000, message = "评论不能超过 2000 字")
    private String content;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 50, message = "昵称不能超过 50 字")
    private String authorName;

    @Size(max = 100, message = "邮箱不能超过 100 字")
    private String authorEmail;

    private Long parentId = 0L;

    private Long replyToId;
}
