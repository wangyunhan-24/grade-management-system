package com.jxust.grade.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理，保证接口出错时也返回统一的 JSON 结构
 * 这里就是 Spring MVC 里统一兜底的地方，相当于在 Servlet 里给每个方法包一层 try/catch
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务自己抛出的异常，比如密码不对、参数不合法
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 其他没预料到的异常，打一条日志，给前端一句友好提示
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        e.printStackTrace();
        return Result.fail(500, "服务器开小差了，请稍后再试");
    }
}
