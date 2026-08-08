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

    /** 相邻小记 id：prevId 为列表顺序中更新的一条，nextId 为更旧的一条；没有则为 null */
    private Long prevId;

    private Long nextId;
}
