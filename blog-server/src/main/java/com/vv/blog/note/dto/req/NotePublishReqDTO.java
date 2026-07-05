package com.vv.blog.note.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class NotePublishReqDTO {

    @NotBlank(message = "正文不能为空")
    private String content;

    private List<String> images;
}
