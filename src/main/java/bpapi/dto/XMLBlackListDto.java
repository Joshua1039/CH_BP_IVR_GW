package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class XMLBlackListDto extends IVRRequestDto {

	
	private String ani; 		// input  Y : 사용 , N : 사용안함
	
	private String blackListYn; // output Y : 사용 , N : 사용안함	// default : "N"
	private String grade; 		// output 공지 후 액션				// default : ""

	// 기본 생성자 추가 (필수)
	public XMLBlackListDto() {
	}

	public XMLBlackListDto(HeaderDto header) {
		this.header = header;
	}

	// Getter & Setter
	public HeaderDto getHeader() {
		return header;
	}

	public void setHeader(HeaderDto header) {
		this.header = header;
	}

//    

	public String getBlackListYn() {
		return blackListYn;
	}

	public void setBlackListYn(String BlackListYn) {
		blackListYn = BlackListYn;
	}

	public String getGrade() {
		return grade;
	}

	public void setGrade(String grade) {
		this.grade = grade;
	}

	@Override
	public String toJson() {
		Gson gson = new GsonBuilder().create();

		JsonObject obj = new JsonObject();
		obj.add("header", gson.toJsonTree(header));
		obj.addProperty("ani", ani);
		obj.addProperty("grade", grade);
		obj.addProperty("BlackListYn", blackListYn);
		return gson.toJson(obj);
	}

	public String getAni() {
		return ani;
	}

	public void setAni(String ani) {
		this.ani = ani;
	}

}
