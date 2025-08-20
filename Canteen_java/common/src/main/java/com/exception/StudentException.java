package com.exception;


import com.result.ResultCodeEnum;
import lombok.Data;

@Data
public class StudentException extends RuntimeException{

    private Integer Code;

    public StudentException(Integer code, String message){
        super(message);
        this.Code = code;
    }

    public StudentException(ResultCodeEnum resultCodeEnum){
        super(resultCodeEnum.getMessage());
        this.Code = resultCodeEnum.getCode();
    }
}
