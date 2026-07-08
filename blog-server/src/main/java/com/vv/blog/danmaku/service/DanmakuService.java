package com.vv.blog.danmaku.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.danmaku.dto.req.DanmakuCreateReqDTO;
import com.vv.blog.danmaku.dto.req.DanmakuPageReqDTO;
import com.vv.blog.danmaku.dto.resp.DanmakuRespDTO;

import java.util.List;

public interface DanmakuService {

    /**
     * 创建一条弹幕，立即上线。
     * 依次过三道闸：IP 限流 -> 长度校验（DTO @Valid 已做）-> 敏感词过滤；
     * 任一不通过抛 ServiceException。登录用户记 user_id，未登录用 IP 哈希生成昵称。
     *
     * @param req    弹幕内容
     * @param ip     访客 IP（限流 + 昵称生成用）
     * @param userId 登录用户 id，未登录传 null
     * @return 新建弹幕 id
     */
    Long create(DanmakuCreateReqDTO req, String ip, Long userId);

    /**
     * 公开接口：拉取最新 N 条已上线弹幕（按创建时间倒序）。
     * 不返回 author_ip，避免向访客泄露其他访客 IP。
     *
     * @param limit 上限 100，默认 50
     * @return 弹幕列表
     */
    List<DanmakuRespDTO> listLatest(Integer limit);

    /**
     * 管理端分页查询，按创建时间倒序。
     */
    IPage<DanmakuRespDTO> page(DanmakuPageReqDTO req);

    /**
     * 逻辑删除一条弹幕（del_flag = 1）。
     */
    void delete(Long id);
}
