package com.example.demo02.controller.RegisterController;


import com.example.demo02.dto.RegisterDto;
import com.example.demo02.dto.EmailRegisterDto;
import com.example.demo02.service.RegisterService;
import com.exception.StudentException;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学生端注册控制器
 * 支持手机号注册和邮箱注册
 */
@Tag(name = "学生注册", description = "学生端注册相关接口")
@RestController
@RequestMapping("/auth")
public class RegisterController {

    @Autowired
    private RegisterService registerService;

    /**
     * 手机号注册
     * @param registerDto 手机号注册信息
     * @return 注册结果
     */
    @Operation(summary = "手机号注册", description = "使用手机号+验证码注册学生账号")
    @PostMapping("/register")
    public Result<String> register(@RequestBody @Valid RegisterDto registerDto){
        try {
        String result = registerService.register(registerDto);
            return Result.success(result, "注册成功");
        } catch (StudentException e) {
            return Result.error(null, e.getMessage());
        } catch (Exception e) {
            return Result.error(null, "注册失败：" + e.getMessage());
        }
    }

    /**
     * 邮箱注册
     * @param emailRegisterDto 邮箱注册信息
     * @return 注册结果
     */
    @Operation(summary = "邮箱注册", description = "使用邮箱+验证码注册学生账号")
    @PostMapping("/email-register")
    public Result<String> emailRegister(@RequestBody @Valid EmailRegisterDto emailRegisterDto){
        try {
            String result = registerService.emailRegister(emailRegisterDto);
            return Result.success(result, "邮箱注册成功");
        } catch (StudentException e) {
            return Result.error(null, e.getMessage());
        } catch (Exception e) {
            return Result.error(null, "邮箱注册失败：" + e.getMessage());
        }
    }
}
