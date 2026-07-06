package com.vv.blog.comment.dto.resp;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class CommentWithRepliesRespDTO extends CommentRespDTO {

    private List<CommentRespDTO> replies;

    private Long replyCount;
}
