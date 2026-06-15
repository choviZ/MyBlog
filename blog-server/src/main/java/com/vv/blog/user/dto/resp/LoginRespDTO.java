package com.vv.blog.user.dto.resp;

import lombok.Data;

@Data
public class LoginRespDTO {

    /** Sa-Token 颁发的 token，前端需放进 Authorization header */
    private String token;

    private Long userId;

    private String username;

    private String nickname;

    private String avatarUrl;
}
