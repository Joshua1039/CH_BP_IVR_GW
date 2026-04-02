package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class XMLPropertiesDto extends IVRRequestDto {
    
	// 응답 결과
	private String type;		//	천재지변, 위기상황, ETC

	// 기본 생성자 추가 (필수)
    public XMLPropertiesDto() {}

    // Getter & Setter
    public HeaderDto getHeader() { return header; }
    
    public void setHeader(HeaderDto header) { this.header = header; }
   
	@Override
	public String toJson() {
		
    	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	obj.add("header", gson.toJsonTree(header));

    	return gson.toJson(obj);
	}
    
    public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}


}
