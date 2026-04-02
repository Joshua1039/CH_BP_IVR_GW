package bpapi.dto;

import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class ApiInfoDto extends IVRRequestDto {

	
	private String ecsReqSpnsorUk;
	private String ecsReqFaxNo;
	private String ecsReqEndYmd;
	private String ecsReqSttYmd;
	private String ecsReqDocTp;
	private String ecsReqGb;
	private String ecsReqPhoneNo;
	private String ret;
	private String responseCode;
	private String tmpResultYN;
	
	// 응답 결과
	private String code;
	private String status;
	private String message;
	   // 기본 생성자 추가 (필수)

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

	@Override
	public String toJson() {
		// TODO Auto-generated method stub
		return null;
	}

	public String getEcsReqSpnsorUk() {
		return ecsReqSpnsorUk;
	}

	public void setEcsReqSpnsorUk(String ecsReqSpnsorUk) {
		this.ecsReqSpnsorUk = ecsReqSpnsorUk;
	}

	public String getEcsReqFaxNo() {
		return ecsReqFaxNo;
	}

	public void setEcsReqFaxNo(String ecsReqFaxNo) {
		this.ecsReqFaxNo = ecsReqFaxNo;
	}

	public String getEcsReqEndYmd() {
		return ecsReqEndYmd;
	}

	public void setEcsReqEndYmd(String ecsReqEndYmd) {
		this.ecsReqEndYmd = ecsReqEndYmd;
	}

	public String getEcsReqSttYmd() {
		return ecsReqSttYmd;
	}

	public void setEcsReqSttYmd(String ecsReqSttYmd) {
		this.ecsReqSttYmd = ecsReqSttYmd;
	}

	public String getEcsReqDocTp() {
		return ecsReqDocTp;
	}

	public void setEcsReqDocTp(String ecsReqDocTp) {
		this.ecsReqDocTp = ecsReqDocTp;
	}

	public String getEcsReqGb() {
		return ecsReqGb;
	}

	public void setEcsReqGb(String ecsReqGb) {
		this.ecsReqGb = ecsReqGb;
	}

	public String getRet() {
		return ret;
	}

	public void setRet(String ret) {
		this.ret = ret;
	}

	public String getResponseCode() {
		return responseCode;
	}

	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}

	public String getEcsReqPhoneNo() {
		return ecsReqPhoneNo;
	}

	public void setEcsReqPhoneNo(String ecsReqPhoneNo) {
		this.ecsReqPhoneNo = ecsReqPhoneNo;
	}

	public String getTmpResultYN() {
		return tmpResultYN;
	}

	public void setTmpResultYN(String tmpResultYN) {
		this.tmpResultYN = tmpResultYN;
	}


}
