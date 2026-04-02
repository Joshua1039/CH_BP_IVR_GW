package bpapi.dto;

import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class CustInfoDto extends IVRRequestDto {

	private String dm_addr; 			// 
	private String dm_zip_no;			//
	private String eu_nm; 				 // 
	private String cust_id;				// 
	private String fax_no;				// 
	private String email;				// 
	private String custMultiYN;         // 이중등록자 Flag
	private String menuMentNo;
	
	// 응답 결과
	private String code;
	private String status;
	private String message;
	   // 기본 생성자 추가 (필수)
    public CustInfoDto() {}
    private Map<String, Object>  requestBody;
    private Map<String, Object> responseBody;
	@Override
	public String toJson() {

 	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	obj.add("header", gson.toJsonTree(header));
    	obj.addProperty("dm_addr", dm_addr);
    	obj.addProperty("dm_zip_no", dm_zip_no);
    	obj.addProperty("eu_nm", eu_nm);
    	obj.addProperty("cust_id", cust_id);
    	obj.addProperty("fax_no", fax_no);
    	obj.addProperty("email", email);
    	obj.addProperty("custMultiYN", custMultiYN);
    	
    	return gson.toJson(obj);
		
	}

	public String getDm_addr() {
		return dm_addr;
	}

	public void setDm_addr(String dm_addr) {
		this.dm_addr = dm_addr;
	}

	public String getDm_zip_no() {
		return dm_zip_no;
	}

	public void setDm_zip_no(String dm_zip_no) {
		this.dm_zip_no = dm_zip_no;
	}

	public String getEu_nm() {
		return eu_nm;
	}

	public void setEu_nm(String eu_nm) {
		this.eu_nm = eu_nm;
	}

	public String getCust_id() {
		return cust_id;
	}

	public void setCust_id(String cust_id) {
		this.cust_id = cust_id;
	}

	public String getFax_no() {
		return fax_no;
	}

	public void setFax_no(String fax_no) {
		this.fax_no = fax_no;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCustMultiYN() {
		return custMultiYN;
	}

	public void setCustMultiYN(String custMultiYN) {
		this.custMultiYN = custMultiYN;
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

	public void setResponseBody(Map<String, Object> body) {
		responseBody = body;
	}
	
	
	public Map<String, Object> getResponseBody(){
		return responseBody;
	}

	public Map<String, Object> getRequestBody() {
		return requestBody;
	}

	public void setRequestBody(Map<String, Object> requestBody) {
		this.requestBody = requestBody;
	}

	public String getMenuMentNo() {
		return menuMentNo;
	}

	public void setMenuMentNo(String menuMentNo) {
		this.menuMentNo = menuMentNo;
	}
	
}
