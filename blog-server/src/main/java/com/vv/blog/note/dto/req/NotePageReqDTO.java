package com.vv.blog.note.dto.req;

import lombok.Data;

@Data
public class NotePageReqDTO {

    private Long current = 1L;

    private Long size = 10L;

    private String keyword;
}
