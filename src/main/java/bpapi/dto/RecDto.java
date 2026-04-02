package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class RecDto extends IVRRequestDto {

	private String serverNumber;		// 이중화 서버 정보

	private String station; 			// 내선번호
	private String overwrite;			// 이전 데이터 덮어쓰기 여부 (0: 덮어쓰지 않음, 1: 덮어 씀) default: 1
	private String updateOptionNumber;  // default: 1
	private String opt1;				// BP UUID $(item.globalInteractionId) 
	private String opt2;				// 성공:S 실패:F 미동의:D
	private String opt3;				// CMA 입력 : IVR
	private String opt4;				// 출금동의 통화시작시간 (yyyyMMddHHmmss)
	private String opt5;				// 출금동의 통화종료시간 (yyyyMMddHHmmss)
	private String opt7;				// 출금동의 통화종료시간 (yyyyMMddHHmmss)
	private String opt20;				// ucid (callkey)
	private String phoneNumber;
	
	private String recIP;
	// 응답 결과
	private String code;
	private String status;
	private String message;
	   // 기본 생성자 추가 (필수)
    public RecDto() {}
	
	@Override
	public String toJson() {

 	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	obj.add("header", gson.toJsonTree(header));
    	obj.addProperty("station", station);
    	obj.addProperty("opt1", opt1);
    	obj.addProperty("opt2", opt2);
    	obj.addProperty("opt3", opt3);
    	obj.addProperty("opt4", opt4);
    	obj.addProperty("opt5", opt5);
    	obj.addProperty("opt7", opt7);
    	obj.addProperty("overwrite", overwrite);
    	obj.addProperty("updateOptionNumber", updateOptionNumber);
    	return gson.toJson(obj);
		
	}
	
	public String getServerNumber() {
		return serverNumber;
	}

	public void setServerNumber(String serverNumber) {
		this.serverNumber = serverNumber;
	}
	
	public RecDto(HeaderDto header) {
		this.header = header;
	}

	public String getStation() {
		return station;
	}

	public void setStation(String station) {
		this.station = station;
	}

	public String getOpt1() {
		return opt1;
	}

	public void setOpt1(String opt1) {
		this.opt1 = opt1;
	}

	public String getOpt2() {
		return opt2;
	}

	public void setOpt2(String opt2) {
		this.opt2 = opt2;
	}

	public String getOpt3() {
		return opt3;
	}

	public void setOpt3(String opt3) {
		this.opt3 = opt3;
	}

	public String getOpt4() {
		return opt4;
	}

	public void setOpt4(String opt4) {
		this.opt4 = opt4;
	}

	public String getOpt5() {
		return opt5;
	}

	public void setOpt5(String opt5) {
		this.opt5 = opt5;
	}

	public String getOpt7() {
		return opt7;
	}

	public void setOpt7(String opt7) {
		this.opt7 = opt7;
	}

	public String getOverwrite() {
		return overwrite;
	}

	public void setOverwrite(String overwrite) {
		this.overwrite = overwrite;
	}

	public String getUpdateOptionNumber() {
		return updateOptionNumber;
	}

	public void setUpdateOptionNumber(String updateOptionNumber) {
		this.updateOptionNumber = updateOptionNumber;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
	
	public String getOpt20() {
		return opt20;
	}

	public void setOpt20(String opt20) {
		this.opt20 = opt20;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getRecIP() {
		return recIP;
	}

	public void setRecIP(String recIP) {
		this.recIP = recIP;
	}
	
}
