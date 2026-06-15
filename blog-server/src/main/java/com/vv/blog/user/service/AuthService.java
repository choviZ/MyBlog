package com.vv.blog.user.service;

import com.vv.blog.user.dto.req.LoginReqDTO;
import com.vv.blog.user.dto.resp.CurrentUserRespDTO;
import com.vv.blog.user.dto.resp.LoginRespDTO;

public interface AuthService {

    LoginRespDTO login(LoginReqDTO req);

    CurrentUserRespDTO current();

    void logout();
}
