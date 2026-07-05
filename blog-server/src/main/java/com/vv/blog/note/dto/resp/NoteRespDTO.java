package com.vv.blog.note.dto.resp;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class NoteRespDTO {

    private Long id;

    private String content;

    private List<String> images;

    private Date createTime;

    private Date updateTime;
}
