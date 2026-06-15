package com.vv.blog.user.dto.resp;

import lombok.Data;

@Data
public class CurrentUserRespDTO {

    private Long userId;

    private String username;

    private String nickname;

    private String avatarUrl;
}
