package com.easygame.chatroom.authservice.handler;

import com.easygame.chatroom.authservice.enums.RespData;
import com.easygame.chatroom.authservice.enums.ResultCode;
import com.easygame.chatroom.authservice.exception.ServerException;
import com.easygame.chatroom.authservice.exception.UnAuthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Objects;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler({RuntimeException.class})
    public ResponseEntity<RespData> runtimeExceptionHandler(RuntimeException ex) {
        //ex.printStackTrace();
        log.error(ex.toString(), ex);
        return new ResponseEntity<>(new RespData<>(ResultCode.INTERNAL_SERVER_ERROR), HttpStatus.OK);
    }


    @ExceptionHandler({Exception.class})
    public ResponseEntity<RespData> globalExceptionHandler(Exception ex) {
        //ex.printStackTrace();
        log.info("Exception 异常：{}", ex.getMessage());
        log.error(ex.toString(), ex);
        return new ResponseEntity<>(new RespData<>(ResultCode.INTERNAL_SERVER_ERROR), HttpStatus.OK);
    }

    /**
     * 非法请求，缺少或无效的 Authorization 头
     */
    @ExceptionHandler({UnAuthorizedException.class})
    public ResponseEntity<RespData> unAuthorizedExceptionHandler(UnAuthorizedException e) {
        log.error("UnAuthorizedException：{} {} ===== {}", e.getCode(), e.getMessage(), e);
        if (Objects.nonNull(e.getData())) {
            return new ResponseEntity<>(new RespData<>(e.getBaseEnum(), e.getData()), HttpStatus.UNAUTHORIZED);
        }
        return new ResponseEntity<>(new RespData<>(e.getBaseEnum()), HttpStatus.OK);
    }

    @ExceptionHandler({AccessDeniedException.class})
    public ResponseEntity<RespData> accessDeniedExceptionHandler(AccessDeniedException e) {
        log.error("AccessDeniedException：{}", e.getMessage());
        log.error(e.toString(), e);
        return new ResponseEntity<>(new RespData<>(ResultCode.UNAUTHORIZED), HttpStatus.OK);
    }

    /**
     * 服務發生例外碩物
     * @param e
     * @return
     */
    @ExceptionHandler({ServerException.class})
    public ResponseEntity<RespData> globalDiorExceptionHandler(ServerException e) {
        log.error("ServerException：{} {} ===== {}", e.getCode(), e.getMessage(), e);
        if (Objects.nonNull(e.getData())) {
            return new ResponseEntity<>(new RespData<>(e.getBaseEnum(), e.getData()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new RespData<>(e.getBaseEnum()), HttpStatus.OK);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<RespData> badCredentialsExceptionHandler(BadCredentialsException e) {
        log.info("用户名或者密码错误都会报Bad credentials错误：{}", e.getMessage());
        return new ResponseEntity<>(new RespData<>(ResultCode.INVALID_ACCOUNT), HttpStatus.OK);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<RespData> disabledExceptionHandler(BadCredentialsException e) {
        log.info("账号已被被禁用：{}", e.getMessage());
        return new ResponseEntity<>(new RespData<>(ResultCode.DISABLED_ACCOUNT), HttpStatus.OK);
    }
}
