package com.vv.blog.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import com.vv.blog.user.dao.entity.UserDO;
import com.vv.blog.user.dao.mapper.UserMapper;
import com.vv.blog.user.dto.req.LoginReqDTO;
import com.vv.blog.user.dto.resp.CurrentUserRespDTO;
import com.vv.blog.user.dto.resp.LoginRespDTO;
import com.vv.blog.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginRespDTO login(LoginReqDTO req) {
        UserDO user = userMapper.selectOne(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getUsername, req.getUsername()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new ServiceException(BaseErrorCode.USER_LOGIN_FAILED);
        }
        StpUtil.login(user.getId());

        LoginRespDTO resp = new LoginRespDTO();
        resp.setToken(StpUtil.getTokenValue());
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setNickname(user.getNickname());
        resp.setAvatarUrl(user.getAvatarUrl());
        return resp;
    }

    @Override
    public CurrentUserRespDTO current() {
        if (!StpUtil.isLogin()) {
            throw new ServiceException(BaseErrorCode.USER_NOT_LOGIN);
        }
        Long userId = StpUtil.getLoginIdAsLong();
        UserDO user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException(BaseErrorCode.USER_NOT_LOGIN);
        }
        CurrentUserRespDTO resp = new CurrentUserRespDTO();
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setNickname(user.getNickname());
        resp.setAvatarUrl(user.getAvatarUrl());
        return resp;
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }
}
