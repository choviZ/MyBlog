package com.vv.blog.siteconfig.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.vv.blog.result.Result;
import com.vv.blog.result.Results;
import com.vv.blog.siteconfig.dto.req.SiteConfigUpdateReqDTO;
import com.vv.blog.siteconfig.dto.resp.SiteConfigRespDTO;
import com.vv.blog.siteconfig.service.SiteConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site-config")
@RequiredArgsConstructor
public class SiteConfigController {

    private final SiteConfigService siteConfigService;

    @GetMapping
    public Result<SiteConfigRespDTO> get() {
        return Results.success(siteConfigService.get());
    }

    @SaCheckLogin
    @PutMapping
    public Result<Void> update(@Valid @RequestBody SiteConfigUpdateReqDTO req) {
        siteConfigService.update(req);
        return Results.success();
    }
}
