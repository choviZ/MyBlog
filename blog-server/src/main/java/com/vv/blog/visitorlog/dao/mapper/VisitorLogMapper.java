package com.vv.blog.visitorlog.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vv.blog.visitorlog.dao.entity.VisitorLogDO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;

public interface VisitorLogMapper extends BaseMapper<VisitorLogDO> {

    /**
     * 统计自指定时间起不同 session_id 的数量(近似 UV)。
     */
    @Select("SELECT COUNT(DISTINCT session_id) FROM visitor_log " +
            "WHERE create_time >= #{start} AND del_flag = 0")
    long countDistinctSessionSince(@Param("start") Date start);
}
