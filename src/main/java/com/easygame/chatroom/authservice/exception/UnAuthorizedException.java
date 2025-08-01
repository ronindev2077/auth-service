package com.easygame.chatroom.authservice.exception;



import com.easygame.chatroom.authservice.enums.BaseEnum;
import lombok.Getter;
import lombok.experimental.Accessors;

@Accessors(chain = true)
public class UnAuthorizedException extends RuntimeException {

    @Getter
    private int code;

    @Getter
    private BaseEnum baseEnum;

    @Getter
    private Object data;

    public UnAuthorizedException(BaseEnum baseEnum) {
        super(baseEnum.getMsg());
        code = baseEnum.getCode();
        this.baseEnum = baseEnum;
    }

    public UnAuthorizedException(BaseEnum baseEnum, Object data) {
        super(baseEnum.getMsg());
        code = baseEnum.getCode();
        this.baseEnum = baseEnum;
        this.data = data;
    }
}
