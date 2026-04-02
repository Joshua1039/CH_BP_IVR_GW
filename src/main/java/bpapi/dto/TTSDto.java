package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class TTSDto extends IVRRequestDto {
	
	/* 요청 필요한 변수 추가 */
	private String ttsMent;
	private String mentSpeed;
	private String maskingType; // 마스킹 타입
	
	/*응답 필요 변수 추가*/
	private int ret;
	private String fileName;
	
    // 기본 생성자 추가 (필수)
    public TTSDto() {}
    
    @Override
    public String toJson() {
    	
    	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	obj.add("header", gson.toJsonTree(header));
    	obj.addProperty("ttsMent", ttsMent);
    	obj.addProperty("mentSpeed", mentSpeed);
    	obj.addProperty("ret", ret);
    	obj.addProperty("fileName", fileName);
    	
    	return gson.toJson(obj);
    }

    public TTSDto(HeaderDto header) {
    	this.header = header;
    }

	public String getTtsMent() {
		return ttsMent;
	}

	public void setTtsMent(String ttsMent) {
		this.ttsMent = ttsMent;
	}

	public String getMentSpeed() {
		return mentSpeed;
	}

	public void setMentSpeed(String mentSpeed) {
		this.mentSpeed = mentSpeed;
	}

	public int getRet() {
		return ret;
	}

	public void setRet(int ret) {
		this.ret = ret;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getMaskingType() {
		return maskingType;
	}

	public void setMaskingType(String maskingType) {
		this.maskingType = maskingType;
	}
	
	
	
}