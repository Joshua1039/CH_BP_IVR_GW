package bpapi.common;

import bpapi.exception.errorCode;

/**
 * 함수 리턴 값을 통일된 방식으로 사용
 * 함수 성공 유무 : isSuccess()
 * 성공 시 getData() 함수로 데이터 가져올 수 있음
 * 실패 시 getMessage() 함수로 에러 메시지 가져올 수 있음
 */
public class FunctionResult<T> {
	
    private boolean success;
    private errorCode message;  // String → errorCode 변경
    private T data;

    // 기본 생성자 추가
    public FunctionResult() {
        this.success = false;
        this.message = null;
        this.data = null;
    }

    public FunctionResult(boolean success, errorCode message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> FunctionResult<T> success(T data) {
        return new FunctionResult<>(true, errorCode.SUCCESS, data); // 성공 시 기본적으로 SUCCESS 코드 사용
    }

    public static <T> FunctionResult<T> failure(errorCode errorCode) {
        return new FunctionResult<>(false, errorCode, null);
    }

    public boolean isSuccess() { return success; }
    public errorCode getMessage() { return message; }  // 변경된 부분
    public T getData() { return data; }
}
