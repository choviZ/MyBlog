package com.vv.blog.note.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.note.dto.req.NotePageReqDTO;
import com.vv.blog.note.dto.req.NotePublishReqDTO;
import com.vv.blog.note.dto.resp.NoteRespDTO;
import com.vv.blog.note.service.NoteService;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    /** 发布小记 */
    @SaCheckLogin
    @PostMapping
    public Result<Long> publish(@Valid @RequestBody NotePublishReqDTO req) {
        return Results.success(noteService.publish(req));
    }

    /** 编辑小记 */
    @SaCheckLogin
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody NotePublishReqDTO req) {
        noteService.update(id, req);
        return Results.success();
    }

    /** 小记详情 */
    @GetMapping("/{id}")
    public Result<NoteRespDTO> detail(@PathVariable Long id) {
        return Results.success(noteService.detail(id));
    }

    /** 小记分页列表 */
    @GetMapping
    public Result<IPage<NoteRespDTO>> page(@ModelAttribute NotePageReqDTO req) {
        return Results.success(noteService.page(req));
    }

    /** 删除小记 */
    @SaCheckLogin
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noteService.delete(id);
        return Results.success();
    }
}
