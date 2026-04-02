package bpapi.exception;

import java.util.Arrays;
import java.util.Collections;		// java 8 이하에서 사용
import java.util.Map;
import java.util.stream.Collectors; // java 9 이상 사용

public enum errorCode {
	/**
	 * SUCCESS("SUCCESS", "성공")
	 */
    SUCCESS("SUCCESS", "성공"),
    /**
     *  EXCEPTION_ERROR("EXCEPTION_ERROR", "Exception 장애")
     */
    EXCEPTION_ERROR("EXCEPTION_ERROR", "Exception 장애"),
    /**
     *  INPUT_HEADER_NULL("INPUT_HEADER_NULL", "헤더값이 들어있지 않습니다."),
     */
    INPUT_HEADER_NULL("INPUT_HEADER_NULL", "헤더값이 들어있지 않습니다."),
    /**
     *  INPUT_PARAM_NULL("INPUT_PARAM_NULL", "요청값이 들어있지 않습니다.")
     */
    INPUT_PARAM_NULL("INPUT_PARAM_NULL", "요청값이 들어있지 않습니다."),
    /**
     *  OUTPUT_PARAM_NULL("OUTPUT_PARAM_NULL", "결과값을 찾을 수 없습니다.")
     */
    OUTPUT_PARAM_NULL("OUTPUT_PARAM_NULL", "결과값을 찾을 수 없습니다."),
    /**
     *  PERMISSION_DENIED("PERMISSION_DENIED", "권한이 없습니다.")
     */
    PERMISSION_DENIED("PERMISSION_DENIED", "권한이 없습니다."),
    /**
     *  FILE_NOT_FOUND("FILE_NOT_FOUND", "해당 파일이 없습니다.")
     */
    FILE_NOT_FOUND("FILE_NOT_FOUND", "해당 파일이 없습니다."),
    /**
     *  METHOD_NOT_FOUND("METHOD_NOT_FOUND", "메소드가 없습니다.")
     */
	METHOD_NOT_FOUND("METHOD_NOT_FOUND", "메소드가 없습니다."),
    /**
     *  TIMEOUT_ERROR("TIMEOUT_ERROR", "타임아웃 발생")
     */
	TIMEOUT_ERROR("TIMEOUT_ERROR", "타임아웃 발생"),
    /**
     *  ERR_CONNECTION_REFUSED("ERR_CONNECTION_REFUSED", "소켓 연결 실패")
     */
	ERR_CONNECTION_REFUSED("ERR_CONNECTION_REFUSED", "소켓 연결 실패"),
    /**
     *  NOT_FOUND_MESSAGE("NOT_FOUND_MESSAGE", "전문등록이 안되어 있습니다.")
     */
	NOT_FOUND_MESSAGE("NOT_FOUND_MESSAGE", "전문등록이 안되어 있습니다."),
    /**
     *  NOT_DEFINED_DATA("NOT_DEFINED_DATA", "데이터 규격이 잘못되었습니다.")
     */
	NOT_DEFINED_DATA("NOT_DEFINED_DATA", "데이터 규격이 잘못되었습니다."),
    /**
     *  ERR_READ_PACKET_MASTER("ERR_READ_PACKET_MASTER", "데이터 규격이 잘못되었습니다.")
     */
	ERR_READ_PACKET_MASTER("ERR_READ_PACKET_MASTER", "데이터 규격이 잘못되었습니다."),
    /**
     *  ERR_READ_HEADER("ERR_READ_HEADER", "헤더 규격이 잘못되었습니다.")
     */
	ERR_READ_HEADER("ERR_READ_HEADER", "헤더 규격이 잘못되었습니다."),
    /**
     *  ERR_READ_BODY("ERR_READ_BODY", "바디 규격이 잘못되었습니다.")
     */
	ERR_READ_BODY("ERR_READ_BODY", "바디 규격이 잘못되었습니다."),
    /**
     *  ERR_SEND_PACKET("ERR_SEND_PACKET", "헤더 패킷 생성 오류")
     */
	ERR_SEND_PACKET("ERR_SEND_PACKET", "헤더 패킷 생성 오류"),
    /**
     *  ERR_RECV_PACKET("ERR_RECV_PACKET", "패킷 파싱 오류")
     */
	ERR_RECV_PACKET("ERR_RECV_PACKET", "패킷 파싱 오류"),
    /**
     *  ERR_INSERT_FAIL("ERR_INSERT_FAIL", "DB insert 실패")
     */
	ERR_INSERT_FAIL("ERR_INSERT_FAIL", "DB insert 실패"),
    /**
     *  ERR_INSERT_FAIL("ERR_INSERT_FAIL", "DB insert 실패")
     */
	ERR_SQL_FAIL("ERR_SQL_FAIL", "DB  SQL 조회 결과 없음"),
	/**
     *  ENCODING_EXCEPTION("ENCODING_EXCEPTION", "인코딩 에러")
     */
	ENCODING_EXCEPTION("ENCODING_EXCEPTION", "인코딩 에러");
	

	
	
	// 아래 소스코드는 고정
    private final String code;
    private final String message;

    private static final Map<String, errorCode> ERROR_CODE_MAP;

//    static {
//        ERROR_CODE_MAP = Arrays.stream(errorCode.values())
//                .collect(Collectors.toUnmodifiableMap(errorCode::getCode, e -> e)); 	// java 9 이상에서 작동 가능
//    }
    
    static {
        ERROR_CODE_MAP = Collections.unmodifiableMap(
            Arrays.stream(errorCode.values())
                .collect(Collectors.toMap(errorCode::getCode, e -> e))); 				// java 8 이하에서 사용
    }

    errorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public static errorCode fromCode(String code) {
    	errorCode errorCode = ERROR_CODE_MAP.get(code);
        if (errorCode == null) {
            throw new IllegalArgumentException("Invalid error code: " + code);
        }
        return errorCode;
    }
}