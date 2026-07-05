package com.vv.blog.note.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.note.dto.req.NotePageReqDTO;
import com.vv.blog.note.dto.req.NotePublishReqDTO;
import com.vv.blog.note.dto.resp.NoteRespDTO;

public interface NoteService {

    Long publish(NotePublishReqDTO req);

    void update(Long id, NotePublishReqDTO req);

    NoteRespDTO detail(Long id);

    IPage<NoteRespDTO> page(NotePageReqDTO req);

    void delete(Long id);
}
