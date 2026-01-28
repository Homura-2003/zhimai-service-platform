package com.tianji.auth.controller;

import com.tianji.common.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 验证码相关接口
 */
@RestController
@RequestMapping("/code")
@Tag(name = "验证码管理")
@RequiredArgsConstructor
public class CodeController {

    @Operation(summary = "获取验证码", description = "根据手机号获取验证码，默认返回123456")
    @PostMapping("/verifycode")
    public R<String> getVerifyCode(
            @Parameter(description = "手机号", required = true)
            @RequestParam String cellPhone) {
        // 写死返回验证码123456
        return R.ok("123456");
    }
}
