package bpapi.bpservice;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Document;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import bpapi.dto.ApiInfoDto;
import bpapi.dto.CustInfoDto;
import bpapi.dto.SocketDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;
import bpapi.util.HttpRequestSender;
import bpapi.util.HttpResult;
import bpapi.util.XMLHandler;

@Service
public class GwaveAPIService {
	
    public static final String GWAVE_ENCODING = "UTF-8";    
    
	public CustInfoDto selectSponser(CustInfoDto custInfoDto) {

		IVRSession session = IVRSessionManager.getSession(custInfoDto.getHeader());
		try {
			if(custInfoDto.getRequestBody().get("rr_id") == null || "".equals(custInfoDto.getRequestBody().get("rr_id").toString())) {
		    	IVRLog.log(session, GwaveAPIService.class, "rr_id is null");
		    	custInfoDto.setHeader(BPutil.headerSet(custInfoDto.getHeader(), errorCode.INPUT_PARAM_NULL));
				return custInfoDto;
			}
			String rr_id = custInfoDto.getRequestBody().get("rr_id").toString();
	        
			Document ivrConfig = session.getIVRConfig();
	      //  String scheme	= "http";
		//	String host 	= XMLHandler.getXmlStr(ivrConfig, "//GWAVE/IP", "192.168.107.201");
			//int port		= XMLHandler.getXmlInt(ivrConfig, "//GWAVE/PORT", 18080);
	      //  String path 	= XMLHandler.getXmlStr(ivrConfig, "//GWAVE/GET", "/sponsor/sponsorReceiptDonateList.etc");
	        
				
	        	String scheme	= "https";
				String host 	= XMLHandler.getXmlStr(ivrConfig, "//APPURL/IP", "ccs.chorogusan.or.kr");
				//int port		= XMLHandler.getXmlInt(ivrConfig, "//APPURL/PORT", 18080);
		        String path 	= XMLHandler.getXmlStr(ivrConfig, "//APPURL/GET", "/dev-rest/sponsor/sponsorReceiptDonateList.etc");
		        
		        
	        String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(host)
	             //   .port(port)
	                .path(path)
	                .queryParam("rr_id", rr_id)
	                .toUriString();
	                
	        HttpGet get = new HttpGet(url);

	        HttpResult response;
			// 요청
			response = HttpRequestSender.sendHttpRequest(
					get, 
					GWAVE_ENCODING, 
					XMLHandler.getXmlInt(ivrConfig, "//GWAVE/CONNTIMEOUT", 3000), 
					XMLHandler.getXmlInt(ivrConfig, "//GWAVE/READTIMEOUT", 5000));
			
			
			//Map<String, Object> json = new Gson().fromJson(response.body, new TypeToken<Map<String, Object>>(){}.getType());

			//custInfoDto.setResponseBody(json);
			//custInfoDto.getRequestBody().toString();
			//custInfoDto.setHeader(BPutil.headerSet(custInfoDto.getHeader(), errorCode.SUCCESS));
			if (response.body == null && response.body.trim().isEmpty()) {
				custInfoDto.setCustMultiYN("N");
				custInfoDto.setMessage("후원자 정보 없음");
				custInfoDto.setHeader(BPutil.headerSet(custInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
				return custInfoDto;
			} 
			
			
				String jsonStr = response.body.toString();
				
			//	IVRLog.log(session, GwaveAPIService.class, "#############jsonStr:" + jsonStr);
			    JsonObject root = JsonParser.parseString(jsonStr).getAsJsonObject();

		        String ret = root.get("RET").getAsString();
		        int responseCode = root.get("ResponseCode").getAsInt();
		        int total = root.get("recordsTotal").getAsInt();

			        JsonArray data = root.getAsJsonArray("data");
			     //   System.out.println("data "+data.toString());
			    //	IVRLog.log(session, GwaveAPIService.class, "##################SEND SVC TO ERS:" + data.toString());
			        JsonObject first = data.get(0).getAsJsonObject();
			        String dm_addr = first.get("dm_addr").getAsString();
			        String dm_zip_no = first.get("dm_zip_no").getAsString();
			        String eu_nm = first.get("eu_nm").getAsString();
			        String cust_id = first.get("cust_id").getAsString();
			        String fax_no = first.get("fax_no").getAsString();
			        String email = first.get("email").getAsString();
			        
			        
			        Map<String, Object> mentMenu = new HashMap<>(); // 매뉴 안내 멘트 체크를 위한 map
			        mentMenu.put("dm_addr", dm_addr);
			        mentMenu.put("fax_no", fax_no);
			        mentMenu.put("email", email);
			        
			     if (total == 1) { // 단일후원자 세팅
			    	
			        custInfoDto.setCustMultiYN("Y");
			        custInfoDto.setCust_id(cust_id);
			        custInfoDto.setMessage("단일 후원자 (Y)영수증 발행");
			        String typeCode = channelCheck(mentMenu); // 메뉴 안내 멘트 체크 
			       // System.out.println("typeCode : "+typeCode);
			        custInfoDto.setMenuMentNo(typeCode);
			        
		        }else if(total > 1){ // 이중등록 후원자 체크 

		        	 String multiYN = checkMatchingFields(data.toString());
		        	 
		        	 if(multiYN.equals("N")) { // 이중등록 후원자 정보 다름
		        		 custInfoDto.setCustMultiYN("N");
		        		 custInfoDto.setMessage("이중등록 후원자 정보 다름 (N)상담원 연결");
		        	 }else { // 이중등록 후원자 이지만 email,fax,dm 정보 동일 (단일로 취급) cust id 저장
		        		 custInfoDto.setCustMultiYN("Y");
		        		 custInfoDto.setMessage("이중등록 후원자 정보 동일 (Y)영수증 발행");
		        		 custInfoDto.setCust_id(multiYN);
		        		 
		     	        String typeCode = channelCheck(mentMenu); // 메뉴 안내 멘트 체크 
				       // System.out.println("typeCode : "+typeCode);
				        custInfoDto.setMenuMentNo(typeCode);
		        		 
		        	 }
		        }
			     
			        custInfoDto.setDm_addr(dm_addr);
			        custInfoDto.setDm_zip_no(dm_zip_no);
			        custInfoDto.setEmail(email);
			        custInfoDto.setEu_nm(eu_nm);
			        custInfoDto.setFax_no(fax_no);
			        custInfoDto.setEmail(email);
			
		
			
		} catch (Exception e) {
			custInfoDto.setCustMultiYN("N");
			custInfoDto.setMessage("후원자 정보 없음");
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			custInfoDto.setHeader(BPutil.headerSet(custInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
			
			//이중등록 테크용 
		//	testtest(custInfoDto);
		}

		return custInfoDto;
	}
	
	
	
	//테스트계 테스트용 
	public CustInfoDto selectSponser_test(CustInfoDto custInfoDto) {

		IVRSession session = IVRSessionManager.getSession(custInfoDto.getHeader());
		IVRLog.log(session, getClass(), "[테스트계] selectSponser_test START");
		try {
			if(custInfoDto.getRequestBody().get("rr_id") == null || "".equals(custInfoDto.getRequestBody().get("rr_id").toString())) {
		    	IVRLog.log(session, GwaveAPIService.class, "rr_id is null");
		    	custInfoDto.setHeader(BPutil.headerSet(custInfoDto.getHeader(), errorCode.INPUT_PARAM_NULL));
				return custInfoDto;
			}
			String rr_id = custInfoDto.getRequestBody().get("rr_id").toString();
	        
			Document ivrConfig = session.getIVRConfig();
	      //  String scheme	= "http";
		//	String host 	= XMLHandler.getXmlStr(ivrConfig, "//GWAVE/IP", "192.168.107.201");
			//int port		= XMLHandler.getXmlInt(ivrConfig, "//GWAVE/PORT", 18080);
	      //  String path 	= XMLHandler.getXmlStr(ivrConfig, "//GWAVE/GET", "/sponsor/sponsorReceiptDonateList.etc");
	        
				
	        	String scheme	= "https";
				String host 	= XMLHandler.getXmlStr(ivrConfig, "//APPURLTEST/IP", "ccs.childfund.or.kr");
				//int port		= XMLHandler.getXmlInt(ivrConfig, "//APPURL/PORT", 18080);
		        String path 	= XMLHandler.getXmlStr(ivrConfig, "//APPURLTEST/GET", "/dev-rest/sponsor/sponsorReceiptDonateList.etc");
		        
		        
	        String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(host)
	             //   .port(port)
	                .path(path)
	                .queryParam("rr_id", rr_id)
	                .toUriString();
	                
	        HttpGet get = new HttpGet(url);

	        HttpResult response;
			// 요청
			response = HttpRequestSender.sendHttpRequest(
					get, 
					GWAVE_ENCODING, 
					XMLHandler.getXmlInt(ivrConfig, "//GWAVE/CONNTIMEOUT", 3000), 
					XMLHandler.getXmlInt(ivrConfig, "//GWAVE/READTIMEOUT", 5000));
			
			
			//Map<String, Object> json = new Gson().fromJson(response.body, new TypeToken<Map<String, Object>>(){}.getType());

			//custInfoDto.setResponseBody(json);
			//custInfoDto.getRequestBody().toString();
			//custInfoDto.setHeader(BPutil.headerSet(custInfoDto.getHeader(), errorCode.SUCCESS));
			if (response.body == null && response.body.trim().isEmpty()) {
				custInfoDto.setCustMultiYN("N");
				custInfoDto.setMessage("후원자 정보 없음");
				custInfoDto.setHeader(BPutil.headerSet(custInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
				return custInfoDto;
			} 
			
			
				String jsonStr = response.body.toString();
				
			//	IVRLog.log(session, GwaveAPIService.class, "#############jsonStr:" + jsonStr);
			    JsonObject root = JsonParser.parseString(jsonStr).getAsJsonObject();

		        String ret = root.get("RET").getAsString();
		        int responseCode = root.get("ResponseCode").getAsInt();
		        int total = root.get("recordsTotal").getAsInt();

			        JsonArray data = root.getAsJsonArray("data");
			     //   System.out.println("data "+data.toString());
			    //	IVRLog.log(session, GwaveAPIService.class, "##################SEND SVC TO ERS:" + data.toString());
			        JsonObject first = data.get(0).getAsJsonObject();
			        String dm_addr = first.get("dm_addr").getAsString();
			        String dm_zip_no = first.get("dm_zip_no").getAsString();
			        String eu_nm = first.get("eu_nm").getAsString();
			        String cust_id = first.get("cust_id").getAsString();
			        String fax_no = first.get("fax_no").getAsString();
			        String email = first.get("email").getAsString();
			        
			        
			        Map<String, Object> mentMenu = new HashMap<>(); // 매뉴 안내 멘트 체크를 위한 map
			        mentMenu.put("dm_addr", dm_addr);
			        mentMenu.put("fax_no", fax_no);
			        mentMenu.put("email", email);
			        
			     if (total == 1) { //단일후원자 세팅
			    	
			        custInfoDto.setCustMultiYN("Y");
			        custInfoDto.setCust_id(cust_id);
			        custInfoDto.setMessage("단일 후원자 (Y)영수증 발행");
			        String typeCode = channelCheck(mentMenu); // 메뉴 안내 멘트 체크 
			       // System.out.println("typeCode : "+typeCode);
			        custInfoDto.setMenuMentNo(typeCode);
			        
		        }else if(total > 1){ // 이중등록 후원자 체크 

		        	 String multiYN = checkMatchingFields(data.toString());
		        	 
		        	 if(multiYN.equals("N")) { // 이중등록 후원자 정보 다름
		        		 custInfoDto.setCustMultiYN("N");
		        		 custInfoDto.setMessage("이중등록 후원자 정보 다름 (N)상담원 연결");
		        	 }else { // 이중등록 후원자 이지만 email,fax,dm 정보 동일 (단일로 취급) cust id 저장
		        		 custInfoDto.setCustMultiYN("Y");
		        		 custInfoDto.setMessage("이중등록 후원자 정보 동일 (Y)영수증 발행");
		        		 custInfoDto.setCust_id(multiYN);
		        		 
		     	        String typeCode = channelCheck(mentMenu); // 메뉴 안내 멘트 체크 
				       // System.out.println("typeCode : "+typeCode);
				        custInfoDto.setMenuMentNo(typeCode);
		        		 
		        	 }
		        }
			     
			        custInfoDto.setDm_addr(dm_addr);
			        custInfoDto.setDm_zip_no(dm_zip_no);
			        custInfoDto.setEmail(email);
			        custInfoDto.setEu_nm(eu_nm);
			        custInfoDto.setFax_no(fax_no);
			        custInfoDto.setEmail(email);
			
		
			
		} catch (Exception e) {
			custInfoDto.setCustMultiYN("N");
			custInfoDto.setMessage("후원자 정보 없음");
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			custInfoDto.setHeader(BPutil.headerSet(custInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
			
			//이중등록 테크용 
		//	testtest(custInfoDto);
		}

		return custInfoDto;
	}
	
	
	
	public ApiInfoDto receiptdonatesend(ApiInfoDto apiInfoDto) {

		IVRSession session = IVRSessionManager.getSession(apiInfoDto.getHeader());
		try {
			if(apiInfoDto.getEcsReqGb() == null || "".equals(apiInfoDto.getEcsReqGb())) {
		    	IVRLog.log(session, GwaveAPIService.class, "ecsReqGb is null");
		    	apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.INPUT_PARAM_NULL));
				return apiInfoDto;
			}
			
			String ecsReqSpnsorUk 	= apiInfoDto.getEcsReqSpnsorUk();
			String ecsReqFaxNo 		= apiInfoDto.getEcsReqFaxNo();
			String ecsReqEndYmd 	= apiInfoDto.getEcsReqEndYmd();
			String ecsReqSttYmd 	= apiInfoDto.getEcsReqSttYmd();
			String ecsReqDocTp 		= apiInfoDto.getEcsReqDocTp();
			String ecsReqGb 		= apiInfoDto.getEcsReqGb();
			String ecsReqPhoneNo    = apiInfoDto.getEcsReqPhoneNo();
			
			
			Gson gson = new Gson();
		      
			Map<String,String> dataMap = new HashMap<String, String>();

			
			if(ecsReqGb.equals("04")) { // 알림톡은 다른 전화번호 입력 시 ecsReqPhoneNo변수에 추가 해주기 위함.
				dataMap.put("ecsReqSpnsorUk", ecsReqSpnsorUk);
				dataMap.put("ecsReqFaxNo", ecsReqFaxNo);
				dataMap.put("ecsReqPhoneNo", ecsReqPhoneNo);
				dataMap.put("ecsReqEndYmd", ecsReqEndYmd);
				dataMap.put("ecsReqSttYmd", ecsReqSttYmd);
				dataMap.put("ecsReqDocTp", ecsReqDocTp);
				dataMap.put("ecsReqGb", ecsReqGb);
			}else {
				dataMap.put("ecsReqSpnsorUk", ecsReqSpnsorUk);
				dataMap.put("ecsReqFaxNo", ecsReqFaxNo);
				dataMap.put("ecsReqEndYmd", ecsReqEndYmd);
				dataMap.put("ecsReqSttYmd", ecsReqSttYmd);
				dataMap.put("ecsReqDocTp", ecsReqDocTp);
				dataMap.put("ecsReqGb", ecsReqGb);
			}
			
	
			
			String json = gson.toJson(dataMap);
			
			Document ivrConfig = session.getIVRConfig();
	        String scheme	= "https";
			String host 	= XMLHandler.getXmlStr(ivrConfig, "//APPURL/IP", "ccs.chorogusan.or.kr");
		//	int port		= XMLHandler.getXmlInt(ivrConfig, "//GWAVE/PORT", 18080);
	        String path 	= XMLHandler.getXmlStr(ivrConfig, "//APPURL/POST", "/dev-rest/sponsor/sponsorReceiptDonateSend.etc");
	        
	        String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(host)
	            //    .port(port)
	                .path(path)
	                .toUriString();
	        
			HttpPost post = new HttpPost(url);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(json, GWAVE_ENCODING));


	        HttpResult response;
			// 요청
			response = HttpRequestSender.sendHttpRequest(
						post, 
						GWAVE_ENCODING, 
						XMLHandler.getXmlInt(ivrConfig, "//GWAVE/CONNTIMEOUT", 3000), 
						XMLHandler.getXmlInt(ivrConfig, "//GWAVE/READTIMEOUT", 5000));
			
			
			//Map<String, Object> responseJson = new Gson().fromJson(response.body, new TypeToken<Map<String, Object>>(){}.getType());
			//socketdto.setResponseBody(responseJson);
			
			if (response.body == null && response.body.trim().isEmpty()) {
				apiInfoDto.setRet("99");
				apiInfoDto.setResponseCode("503");
				return apiInfoDto;
			} 
			
			JsonObject resJson = JsonParser.parseString(response.body).getAsJsonObject();

			String code = resJson.get("ResponseCode").getAsString();
			String ret = resJson.get("RET").getAsString();

			apiInfoDto.setRet(ret);
			apiInfoDto.setResponseCode(code);
			
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.SUCCESS));
		} catch (Exception e) {
			apiInfoDto.setRet("99");
			apiInfoDto.setResponseCode("503");
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
		}

		return apiInfoDto;
	}

	
	//테스트계 기부금영수증 발행용
	public ApiInfoDto receiptdonatesend_test(ApiInfoDto apiInfoDto) {

		IVRSession session = IVRSessionManager.getSession(apiInfoDto.getHeader());
		IVRLog.log(session, getClass(), "[테스트계] receiptdonatesend_test START");
		try {
			if(apiInfoDto.getEcsReqGb() == null || "".equals(apiInfoDto.getEcsReqGb())) {
		    	IVRLog.log(session, GwaveAPIService.class, "ecsReqGb is null");
		    	apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.INPUT_PARAM_NULL));
				return apiInfoDto;
			}
			
			String ecsReqSpnsorUk 	= apiInfoDto.getEcsReqSpnsorUk();
			String ecsReqFaxNo 		= apiInfoDto.getEcsReqFaxNo();
			String ecsReqEndYmd 	= apiInfoDto.getEcsReqEndYmd();
			String ecsReqSttYmd 	= apiInfoDto.getEcsReqSttYmd();
			String ecsReqDocTp 		= apiInfoDto.getEcsReqDocTp();
			String ecsReqGb 		= apiInfoDto.getEcsReqGb();
			String ecsReqPhoneNo    = apiInfoDto.getEcsReqPhoneNo();
			
			
			Gson gson = new Gson();
		      
			Map<String,String> dataMap = new HashMap<String, String>();

			
			if(ecsReqGb.equals("04")) { // 알림톡은 다른 전화번호 입력 시 ecsReqPhoneNo변수에 추가 해주기 위함.
				dataMap.put("ecsReqSpnsorUk", ecsReqSpnsorUk);
				dataMap.put("ecsReqFaxNo", ecsReqFaxNo);
				dataMap.put("ecsReqPhoneNo", ecsReqPhoneNo);
				dataMap.put("ecsReqEndYmd", ecsReqEndYmd);
				dataMap.put("ecsReqSttYmd", ecsReqSttYmd);
				dataMap.put("ecsReqDocTp", ecsReqDocTp);
				dataMap.put("ecsReqGb", ecsReqGb);
			}else {
				dataMap.put("ecsReqSpnsorUk", ecsReqSpnsorUk);
				dataMap.put("ecsReqFaxNo", ecsReqFaxNo);
				dataMap.put("ecsReqEndYmd", ecsReqEndYmd);
				dataMap.put("ecsReqSttYmd", ecsReqSttYmd);
				dataMap.put("ecsReqDocTp", ecsReqDocTp);
				dataMap.put("ecsReqGb", ecsReqGb);
			}
			
	
			
			String json = gson.toJson(dataMap);
			
			Document ivrConfig = session.getIVRConfig();
	        String scheme	= "https";
			String host 	= XMLHandler.getXmlStr(ivrConfig, "//APPURLTEST/IP", "ccs.childfund.or.kr");
		//	int port		= XMLHandler.getXmlInt(ivrConfig, "//GWAVE/PORT", 18080);
	        String path 	= XMLHandler.getXmlStr(ivrConfig, "//APPURLTEST/POST", "/dev-rest/sponsor/sponsorReceiptDonateSend.etc");
	        
	      
	        
	        
	        String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(host)
	            //    .port(port)
	                .path(path)
	                .toUriString();
	        
			HttpPost post = new HttpPost(url);
			 // IVRLog.log(session, getClass(), "[테스트계] receiptdonatesend_test URL : "+url + "host :"+host);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(json, GWAVE_ENCODING));


	        HttpResult response;
			// 요청
			response = HttpRequestSender.sendHttpRequest(
						post, 
						GWAVE_ENCODING, 
						XMLHandler.getXmlInt(ivrConfig, "//GWAVE/CONNTIMEOUT", 3000), 
						XMLHandler.getXmlInt(ivrConfig, "//GWAVE/READTIMEOUT", 5000));
			
			
			//Map<String, Object> responseJson = new Gson().fromJson(response.body, new TypeToken<Map<String, Object>>(){}.getType());
			//socketdto.setResponseBody(responseJson);
			
			if (response.body == null && response.body.trim().isEmpty()) {
				apiInfoDto.setRet("99");
				apiInfoDto.setResponseCode("503");
				return apiInfoDto;
			} 
			
			JsonObject resJson = JsonParser.parseString(response.body).getAsJsonObject();

			String code = resJson.get("ResponseCode").getAsString();
			String ret = resJson.get("RET").getAsString();

			apiInfoDto.setRet(ret);
			apiInfoDto.setResponseCode(code);
			
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.SUCCESS));
		} catch (Exception e) {
			apiInfoDto.setRet("99");
			apiInfoDto.setResponseCode("503");
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
		}

		return apiInfoDto;
	}
	
	
	// 이중등록 후원자 발송 전용

	public ApiInfoDto receiptdonatesendList(ApiInfoDto apiInfoDto,String custId) {
		IVRSession session = IVRSessionManager.getSession(apiInfoDto.getHeader());
		try {
			if(apiInfoDto.getEcsReqGb() == null || "".equals(apiInfoDto.getEcsReqGb())) {
		    	IVRLog.log(session, GwaveAPIService.class, "ecsReqGb is null");
		    	apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.INPUT_PARAM_NULL));
				return apiInfoDto;
			}
			
//			String ecsReqSpnsorUk 	= apiInfoDto.getEcsReqSpnsorUk();
			String ecsReqSpnsorUk 	= custId;
			String ecsReqFaxNo 		= apiInfoDto.getEcsReqFaxNo();
			String ecsReqEndYmd 	= apiInfoDto.getEcsReqEndYmd();
			String ecsReqSttYmd 	= apiInfoDto.getEcsReqSttYmd();
			String ecsReqDocTp 		= apiInfoDto.getEcsReqDocTp();
			String ecsReqGb 		= apiInfoDto.getEcsReqGb();
			String ecsReqPhoneNo    = apiInfoDto.getEcsReqPhoneNo();
			
			
			Gson gson = new Gson();
		      
			Map<String,String> dataMap = new HashMap<String, String>();

			
			if(ecsReqGb.equals("04")) { // 알림톡은 다른 전화번호 입력 시 ecsReqPhoneNo변수에 추가 해주기 위함.
				dataMap.put("ecsReqSpnsorUk", ecsReqSpnsorUk);
				dataMap.put("ecsReqFaxNo", ecsReqFaxNo);
				dataMap.put("ecsReqPhoneNo", ecsReqPhoneNo);
				dataMap.put("ecsReqEndYmd", ecsReqEndYmd);
				dataMap.put("ecsReqSttYmd", ecsReqSttYmd);
				dataMap.put("ecsReqDocTp", ecsReqDocTp);
				dataMap.put("ecsReqGb", ecsReqGb);
			}else {
				dataMap.put("ecsReqSpnsorUk", ecsReqSpnsorUk);
				dataMap.put("ecsReqFaxNo", ecsReqFaxNo);
				dataMap.put("ecsReqEndYmd", ecsReqEndYmd);
				dataMap.put("ecsReqSttYmd", ecsReqSttYmd);
				dataMap.put("ecsReqDocTp", ecsReqDocTp);
				dataMap.put("ecsReqGb", ecsReqGb);
			}
			
	
			
			String json = gson.toJson(dataMap);
			
			Document ivrConfig = session.getIVRConfig();
	        String scheme	= "https";
			String host 	= XMLHandler.getXmlStr(ivrConfig, "//APPURL/IP", "ccs.chorogusan.or.kr");
		//	int port		= XMLHandler.getXmlInt(ivrConfig, "//GWAVE/PORT", 18080);
	        String path 	= XMLHandler.getXmlStr(ivrConfig, "//APPURL/POST", "/dev-rest/sponsor/sponsorReceiptDonateSend.etc");
	        
	        String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(host)
	            //    .port(port)
	                .path(path)
	                .toUriString();
	        
			HttpPost post = new HttpPost(url);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(json, GWAVE_ENCODING));


	        HttpResult response;
			// 요청
			response = HttpRequestSender.sendHttpRequest(
						post, 
						GWAVE_ENCODING, 
						XMLHandler.getXmlInt(ivrConfig, "//GWAVE/CONNTIMEOUT", 3000), 
						XMLHandler.getXmlInt(ivrConfig, "//GWAVE/READTIMEOUT", 5000));
			
			
			//Map<String, Object> responseJson = new Gson().fromJson(response.body, new TypeToken<Map<String, Object>>(){}.getType());
			//socketdto.setResponseBody(responseJson);
			
			if (response.body == null && response.body.trim().isEmpty()) {
				IVRLog.log(session, GwaveAPIService.class, "알림톡 발송 API 요청 바디 내용없음");
				apiInfoDto.setRet("99");
				apiInfoDto.setResponseCode("503");
				return apiInfoDto;
			} 
			
			JsonObject resJson = JsonParser.parseString(response.body).getAsJsonObject();

		//	IVRLog.log(session, GwaveAPIService.class, "################## 알림톡 발송 API 요청 바디 내용있음: "+resJson.toString());

			String code = resJson.get("ResponseCode").getAsString();
			String ret = resJson.get("RET").getAsString();

			apiInfoDto.setRet(ret);
			apiInfoDto.setResponseCode(code);
			apiInfoDto.setTmpResultYN("Y");			
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.SUCCESS));
		} catch (Exception e) {
			apiInfoDto.setRet("99");
			apiInfoDto.setResponseCode("503");
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
		}

		return apiInfoDto;
	}
	
	
	// 테스트용 이중등록 후원자 발송 전용

	public ApiInfoDto receiptdonatesendList_test(ApiInfoDto apiInfoDto,String custId) {
		IVRSession session = IVRSessionManager.getSession(apiInfoDto.getHeader());
		IVRLog.log(session, getClass(), "[테스트계] receiptdonatesendList_test START");
		try {
			if(apiInfoDto.getEcsReqGb() == null || "".equals(apiInfoDto.getEcsReqGb())) {
		    	IVRLog.log(session, GwaveAPIService.class, "ecsReqGb is null");
		    	apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.INPUT_PARAM_NULL));
				return apiInfoDto;
			}
			
//			String ecsReqSpnsorUk 	= apiInfoDto.getEcsReqSpnsorUk();
			String ecsReqSpnsorUk 	= custId;
			String ecsReqFaxNo 		= apiInfoDto.getEcsReqFaxNo();
			String ecsReqEndYmd 	= apiInfoDto.getEcsReqEndYmd();
			String ecsReqSttYmd 	= apiInfoDto.getEcsReqSttYmd();
			String ecsReqDocTp 		= apiInfoDto.getEcsReqDocTp();
			String ecsReqGb 		= apiInfoDto.getEcsReqGb();
			String ecsReqPhoneNo    = apiInfoDto.getEcsReqPhoneNo();
			
			
			Gson gson = new Gson();
		      
			Map<String,String> dataMap = new HashMap<String, String>();

			
			if(ecsReqGb.equals("04")) { // 알림톡은 다른 전화번호 입력 시 ecsReqPhoneNo변수에 추가 해주기 위함.
				dataMap.put("ecsReqSpnsorUk", ecsReqSpnsorUk);
				dataMap.put("ecsReqFaxNo", ecsReqFaxNo);
				dataMap.put("ecsReqPhoneNo", ecsReqPhoneNo);
				dataMap.put("ecsReqEndYmd", ecsReqEndYmd);
				dataMap.put("ecsReqSttYmd", ecsReqSttYmd);
				dataMap.put("ecsReqDocTp", ecsReqDocTp);
				dataMap.put("ecsReqGb", ecsReqGb);
			}else {
				dataMap.put("ecsReqSpnsorUk", ecsReqSpnsorUk);
				dataMap.put("ecsReqFaxNo", ecsReqFaxNo);
				dataMap.put("ecsReqEndYmd", ecsReqEndYmd);
				dataMap.put("ecsReqSttYmd", ecsReqSttYmd);
				dataMap.put("ecsReqDocTp", ecsReqDocTp);
				dataMap.put("ecsReqGb", ecsReqGb);
			}
			
	
			
			String json = gson.toJson(dataMap);
			
			Document ivrConfig = session.getIVRConfig();
	        String scheme	= "https";
			String host 	= XMLHandler.getXmlStr(ivrConfig, "//APPURLTEST/IP", "ccs.childfund.or.kr");
		//	int port		= XMLHandler.getXmlInt(ivrConfig, "//GWAVE/PORT", 18080);
	        String path 	= XMLHandler.getXmlStr(ivrConfig, "//APPURLTEST/POST", "/dev-rest/sponsor/sponsorReceiptDonateSend.etc");
	        
	        String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(host)
	            //    .port(port)
	                .path(path)
	                .toUriString();
	        
			HttpPost post = new HttpPost(url);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(json, GWAVE_ENCODING));


	        HttpResult response;
			// 요청
			response = HttpRequestSender.sendHttpRequest(
						post, 
						GWAVE_ENCODING, 
						XMLHandler.getXmlInt(ivrConfig, "//GWAVE/CONNTIMEOUT", 3000), 
						XMLHandler.getXmlInt(ivrConfig, "//GWAVE/READTIMEOUT", 5000));
			
			
			//Map<String, Object> responseJson = new Gson().fromJson(response.body, new TypeToken<Map<String, Object>>(){}.getType());
			//socketdto.setResponseBody(responseJson);
			
			if (response.body == null && response.body.trim().isEmpty()) {
				IVRLog.log(session, GwaveAPIService.class, "알림톡 발송 API 요청 바디 내용없음");
				apiInfoDto.setRet("99");
				apiInfoDto.setResponseCode("503");
				return apiInfoDto;
			} 
			
			JsonObject resJson = JsonParser.parseString(response.body).getAsJsonObject();

		//	IVRLog.log(session, GwaveAPIService.class, "################## 알림톡 발송 API 요청 바디 내용있음: "+resJson.toString());

			String code = resJson.get("ResponseCode").getAsString();
			String ret = resJson.get("RET").getAsString();

			apiInfoDto.setRet(ret);
			apiInfoDto.setResponseCode(code);
			apiInfoDto.setTmpResultYN("Y");			
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.SUCCESS));
		} catch (Exception e) {
			apiInfoDto.setRet("99");
			apiInfoDto.setResponseCode("503");
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
		}

		return apiInfoDto;
	}
	
	
	
	public String checkMatchingFields(String rawData) {
	    if (rawData == null || rawData.trim().isEmpty()) {
	        return "N"; // 입력이 비었을 때
	    }

	    // JSON 문자열을 List<Map<String,String>> 로 변환
	    Gson gson = new Gson();
	    Type listType = new TypeToken<List<Map<String, String>>>() {}.getType();
	    List<Map<String, String>> customerList = gson.fromJson(rawData, listType);

	    if (customerList == null || customerList.isEmpty()) {
	        return "N"; // 파싱 실패 or 빈 배열
	    }

	    Set<String> addressSet = new HashSet<>();
	    Set<String> emailSet = new HashSet<>();
	    Set<String> faxSet = new HashSet<>();
	    List<String> custIdList = new ArrayList<>();

	    for (Map<String, String> customer : customerList) {
	        String addr = customer.getOrDefault("dm_addr", "");
	        String email = customer.getOrDefault("email", "");
	        String fax = customer.getOrDefault("fax_no", "");
	        String custId = customer.getOrDefault("cust_id", "");

	        addressSet.add(addr);
	        emailSet.add(email);
	        faxSet.add(fax);

	        if (!custId.isEmpty()) {
	            custIdList.add(custId);
	        }
	    }

	    boolean addrSame = (addressSet.size() == 1);
	    boolean emailSame = (emailSet.size() == 1);
	    boolean faxSame = (faxSet.size() == 1);

	    // 🔥 최종 결과
	    if (addrSame && emailSame && faxSame) {
	        // cust_id 여러 개를 콤마로 합쳐서 리턴
	        return String.join(",", custIdList);
	    } else {
	        return "N";
	    }
	}

	public String channelCheck(Map<String, Object> rethm) {
        boolean hasEmail = rethm.containsKey("email") && isValid(rethm.get("email"));
        boolean hasFax = rethm.containsKey("fax_no") && isValid(rethm.get("fax_no"));
        boolean hasAddr = rethm.containsKey("dm_addr") && isValid(rethm.get("dm_addr"));

        // 채널 타입 코드 판별
        if (!hasEmail && !hasAddr) {
            return "03"; // 팩스만 (기본)
        } else if (hasEmail && !hasAddr) {
            return "05"; // 이메일 + 팩스
        } else if (!hasEmail && hasAddr) {
            return "07"; // 팩스 + 우편
        } else {
            return "08"; // 이메일 + 팩스 + 우편
        }
    }

    // 유효한 값인지 검사하는 메서드 (null 또는 빈 문자열 체크)
    private boolean isValid(Object value) {
        return value != null && !value.toString().trim().isEmpty();
    }
    
    
    
	public void testtest(CustInfoDto custInfoDto) {
		
		
		String jsonStr = "{\"RET\":\"00\",\"ResponseCode\":200,\"data\":[{\"dm_addr\":\">서울특별시 서초구 반포대로28길8, 4층 (주)ECS텔레콤 인사관리팀 민진홍 님 (서초동,일홍빌딩)\",\"dm_zip_no\":\"06648\",\"eu_nm\":\"(주)ECS텔레콤\",\"cust_id\":\"20001184438\",\"fax_no\":\"0234158339\",\"email\":\"jhmin@ecstel.co.kr\"},{\"dm_addr\":\">서울특별시 서초구 반포대로28길8, 4층 (주)ECS텔레콤 인사관리팀 민진홍 님 (서초동,일홍빌딩)\",\"dm_zip_no\":\"06648\",\"eu_nm\":\"(주)ECS텔레콤\",\"cust_id\":\"20001184438\",\"fax_no\":\"0234158339\",\"email\":\"jhmin@ecstel.co.kr\"}],\"recordsTotal\":2}";
	    JsonObject root = JsonParser.parseString(jsonStr).getAsJsonObject();

        String ret = root.get("RET").getAsString();
        int responseCode = root.get("ResponseCode").getAsInt();
        int total = root.get("recordsTotal").getAsInt();

	        JsonArray data = root.getAsJsonArray("data");
	      //  System.out.println("data "+data.toString());
	        JsonObject first = data.get(0).getAsJsonObject();
	        String dm_addr = first.get("dm_addr").getAsString();
	        String dm_zip_no = first.get("dm_zip_no").getAsString();
	        String eu_nm = first.get("eu_nm").getAsString();
	        String cust_id = first.get("cust_id").getAsString();
	        String fax_no = first.get("fax_no").getAsString();
	        String email = first.get("email").getAsString();
	        
	        
	        Map<String, Object> mentMenu = new HashMap<>(); // 매뉴 안내 멘트 체크를 위한 map
	        mentMenu.put("dm_addr", dm_addr);
	        mentMenu.put("fax_no", fax_no);
	        mentMenu.put("email", email);
	        
	     if (total == 1) { //단일후원자 세팅
	    	
	        custInfoDto.setCustMultiYN("Y");
	        custInfoDto.setCust_id(cust_id);
	        custInfoDto.setMessage("단일 후원자 (Y)영수증 발행");
	        String typeCode = channelCheck(mentMenu); // 메뉴 안내 멘트 체크 
	      //  System.out.println("typeCode : "+typeCode);
	        custInfoDto.setMenuMentNo(typeCode);
	        
        }else if(total > 1){ // 이중등록 후원자 체크 

        	 String multiYN = checkMatchingFields(data.toString());
        	 
        	 if(multiYN.equals("N")) { // 이중등록 후원자 정보 다름
        		 custInfoDto.setCustMultiYN("N");
        		 custInfoDto.setMessage("이중등록 후원자 정보 다름 (N)상담원 연결");
        	 }else { // 이중등록 후원자 이지만 email,fax,dm 정보 동일 (단일로 취급) cust id 저장
        		 custInfoDto.setCustMultiYN("Y");
        		 custInfoDto.setMessage("이중등록 후원자 정보 동일 (Y)영수증 발행");
        		 custInfoDto.setCust_id(multiYN);
        		 
     	        String typeCode = channelCheck(mentMenu); // 메뉴 안내 멘트 체크 
		      //  System.out.println("typeCode : "+typeCode);
		        custInfoDto.setMenuMentNo(typeCode);
        		 
        	 }
        }
	     
	        custInfoDto.setDm_addr(dm_addr);
	        custInfoDto.setDm_zip_no(dm_zip_no);
	        custInfoDto.setEmail(email);
	        custInfoDto.setEu_nm(eu_nm);
	        custInfoDto.setFax_no(fax_no);
	        custInfoDto.setEmail(email);
	
	        
    }
    
}
