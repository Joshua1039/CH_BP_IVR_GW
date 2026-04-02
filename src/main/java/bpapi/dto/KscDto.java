package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class KscDto extends IVRRequestDto {

	/* 요청 필요한 변수 추가 */
	private String ttsMent;
	private String ttsType;
	private String Ksc5601Ment;
	
	public String getTtsType() {
		return ttsType;
	}
	public void setTtsType(String ttsType) {
		this.ttsType = ttsType;
	}
	public String getTtsMent() {
		return ttsMent;
	}
	public void setTtsMent(String ttsMent) {
		this.ttsMent = ttsMent;
	}
	public String getKsc5601Ment() {
		return Ksc5601Ment;
	}
	public void setKsc5601Ment(String retKsc5601) {
		this.Ksc5601Ment = retKsc5601;
	}
	public HeaderDto getHeader() {
		return header;
	}
	public void setHeader(HeaderDto header) {
		this.header = header;
	}
	@Override
	public String toJson() {
    	
    	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	obj.add("header", gson.toJsonTree(header));
    	obj.addProperty("ttsMent", ttsMent);
    	obj.addProperty("ttsType", ttsType);
    	obj.addProperty("Ksc5601Ment", Ksc5601Ment);
    	
    	return gson.toJson(obj);
	}
}
