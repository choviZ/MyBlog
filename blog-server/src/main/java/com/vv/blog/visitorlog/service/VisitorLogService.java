package com.vv.blog.visitorlog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vv.blog.visitorlog.dto.req.VisitorLogCreateReqDTO;
import com.vv.blog.visitorlog.dto.req.VisitorLogPageReqDTO;
import com.vv.blog.visitorlog.dto.resp.VisitorLogRespDTO;

import java.util.Date;

public interface VisitorLogService {

    /**
     * 异步记录一条访客访问日志。
     *
     * 通过专用线程池 {@code visitorLogExecutor} 异步落库，调用方不阻塞；
     * 内部对异常做兜底（仅 log.warn，不抛出），保证打点失败不影响访客请求。
     *
     * @param req       前端打点报文（路径、路由名、文章 id、referer、sessionId）
     * @param ip        访客 IP，存全量；同时写入 ip_hash 供聚合统计
     * @param userAgent User-Agent 头，截断至 500 字符后入库
     * @param userId    登录用户 id，未登录传 null
     */
    void record(VisitorLogCreateReqDTO req, String ip, String userAgent, Long userId);

    /**
     * 管理端分页查询访客日志，按创建时间倒序。
     *
     * 返回结果中的 IP 已脱敏（IPv4 末段替换为 *），不向前端暴露完整 IP。
     *
     * @param req 分页与筛选条件（current/size/ip/path/articleId/startDate/endDate），
     *            size 上限 50
     * @return 分页结果，records 中为脱敏后的访客日志
     */
    IPage<VisitorLogRespDTO> page(VisitorLogPageReqDTO req);

    /**
     * 清理指定时间点及之前的访客日志（逻辑删除：置 del_flag = 1）。
     *
     * @param endDate 截止时间（含），为 null 时直接返回 0 不执行
     * @return 受影响行数
     */
    int deleteBefore(Date endDate);
}
