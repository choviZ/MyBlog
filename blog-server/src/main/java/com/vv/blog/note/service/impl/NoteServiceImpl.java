package com.vv.blog.note.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import com.vv.blog.note.dao.entity.NoteDO;
import com.vv.blog.note.dao.mapper.NoteMapper;
import com.vv.blog.note.dto.req.NotePageReqDTO;
import com.vv.blog.note.dto.req.NotePublishReqDTO;
import com.vv.blog.note.dto.resp.NoteRespDTO;
import com.vv.blog.note.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private static final long PAGE_SIZE_LIMIT = 50L;

    private static final int MAX_IMAGES = 9;

    private final NoteMapper noteMapper;

    @Override
    public Long publish(NotePublishReqDTO req) {
        NoteDO note = new NoteDO();
        BeanUtil.copyProperties(req, note);
        validateImages(note.getImages());
        noteMapper.insert(note);
        return note.getId();
    }

    @Override
    public void update(Long id, NotePublishReqDTO req) {
        NoteDO existing = noteMapper.selectById(id);
        if (existing == null) {
            throw new ServiceException(BaseErrorCode.NOTE_NOT_FOUND);
        }
        BeanUtil.copyProperties(req, existing);
        validateImages(existing.getImages());
        noteMapper.updateById(existing);
    }

    @Override
    public NoteRespDTO detail(Long id) {
        NoteDO note = noteMapper.selectById(id);
        if (note == null) {
            throw new ServiceException(BaseErrorCode.NOTE_NOT_FOUND);
        }
        NoteRespDTO resp = BeanUtil.copyProperties(note, NoteRespDTO.class);
        resp.setPrevId(findNeighborId(note, true));
        resp.setNextId(findNeighborId(note, false));
        return resp;
    }

    @Override
    public IPage<NoteRespDTO> page(NotePageReqDTO req) {
        long size = Math.min(req.getSize() == null ? 10L : req.getSize(), PAGE_SIZE_LIMIT);
        long current = req.getCurrent() == null ? 1L : req.getCurrent();
        Page<NoteDO> page = new Page<>(current, size);

        LambdaQueryWrapper<NoteDO> qw = new LambdaQueryWrapper<NoteDO>()
                .like(StrUtil.isNotBlank(req.getKeyword()), NoteDO::getContent, req.getKeyword())
                .orderByDesc(NoteDO::getCreateTime);

        IPage<NoteDO> result = noteMapper.selectPage(page, qw);
        return result.convert(note -> BeanUtil.copyProperties(note, NoteRespDTO.class));
    }

    /**
     * 查询相邻小记 id，列表按 createTime 降序排列。
     *
     * @param note  当前小记
     * @param newer 为 true 时查列表顺序中靠前（更新）的一条，否则查靠后（更旧）的一条
     * @return 相邻小记 id，不存在则为 null
     */
    private Long findNeighborId(NoteDO note, boolean newer) {
        LambdaQueryWrapper<NoteDO> qw = new LambdaQueryWrapper<>();
        if (newer) {
            qw.and(w -> w.gt(NoteDO::getCreateTime, note.getCreateTime())
                            .or(o -> o.eq(NoteDO::getCreateTime, note.getCreateTime())
                                    .gt(NoteDO::getId, note.getId())))
                    .orderByAsc(NoteDO::getCreateTime)
                    .orderByAsc(NoteDO::getId);
        } else {
            qw.and(w -> w.lt(NoteDO::getCreateTime, note.getCreateTime())
                            .or(o -> o.eq(NoteDO::getCreateTime, note.getCreateTime())
                                    .lt(NoteDO::getId, note.getId())))
                    .orderByDesc(NoteDO::getCreateTime)
                    .orderByDesc(NoteDO::getId);
        }
        qw.last("LIMIT 1");
        NoteDO neighbor = noteMapper.selectOne(qw);
        return neighbor == null ? null : neighbor.getId();
    }

    @Override
    public void delete(Long id) {
        NoteDO note = noteMapper.selectById(id);
        if (note == null) {
            throw new ServiceException(BaseErrorCode.NOTE_NOT_FOUND);
        }
        noteMapper.deleteById(id);
    }

    private void validateImages(List<String> images) {
        if (images != null && images.size() > MAX_IMAGES) {
            throw new ServiceException(BaseErrorCode.NOTE_TOO_MANY_IMAGES);
        }
    }
}
