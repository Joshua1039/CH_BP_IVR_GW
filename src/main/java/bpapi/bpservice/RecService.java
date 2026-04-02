package bpapi.bpservice;

import java.util.HashMap;
import java.util.Map;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Document;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import bpapi.dto.RecDto;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.HttpRequestSender;
import bpapi.util.HttpResult;
import bpapi.util.XMLHandler;


@Service
public class RecService {
	
	
	private static final String REC_ENCODING = "UTF-8";
	
	public ResponseEntity<String> recStart(RecDto recDto,String ipAddress) {
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);

		IVRSession session = IVRSessionManager.getSession(recDto.getHeader());
		Document ivrConfig = session.getIVRConfig();
		
		Gson gson = new Gson();
		Map<String,String> dataMap = new HashMap<String, String>();

		dataMap.put("station", recDto.getStation());
		dataMap.put("opt1", recDto.getOpt1());
		dataMap.put("opt3", recDto.getOpt3());
		dataMap.put("opt7", recDto.getOpt7());
		
		String json = gson.toJson(dataMap);
		try {
			// 이중화 구성 어떻게 세팅할지 확인해야함
			String scheme	= "http";
			String ip 		= XMLHandler.getXmlStr(ivrConfig,ipAddress, "192.168.217.29");	// default 세팅 안하고 테스트
			int port		= XMLHandler.getXmlInt(ivrConfig, "//REC/PORT", 18080);	// default 세팅 안하고 테스트
			String path		= XMLHandler.getXmlStr(ivrConfig, "//REC/URL[@type='START']", "/call-server/tag-start-call/common/v2");
	        String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(ip)
	                .port(port)
	                .path(path)
	                .toUriString();

			HttpPost post = new HttpPost(url);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(json, "UTF-8"));
					
			HttpResult response = HttpRequestSender.sendHttpRequest(
						post, 
						REC_ENCODING, 
						XMLHandler.getXmlInt(ivrConfig, "//REC/CONNTIMEOUT", 3000), 
						XMLHandler.getXmlInt(ivrConfig, "//REC/READTIMEOUT", 5000)
					);
			
			// JSON 파싱
			JsonObject resJson = JsonParser.parseString(response.body).getAsJsonObject();

			String code = resJson.get("code").getAsString();
			String message = resJson.get("message").getAsString();
			String status = resJson.get("status").getAsString();

			recDto.setCode(code);
			recDto.setMessage(message);
			recDto.setStatus(status);
			
			return new ResponseEntity<>("OK", headers, HttpStatus.OK);
			
		} catch (Exception e) {
			IVRLog.error(session, RecService.class, "FAILED TO SEND REC [START] :" + e.toString(), e);
			return new ResponseEntity<>("FAILED TO SEND REC [START] : " + e.toString(), headers, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}

	
	public  ResponseEntity<String> sendRecAPIEnd(RecDto recDto,String ipAddress) {
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);
		
		
		IVRSession session = IVRSessionManager.getSession(recDto.getHeader());
		Document ivrConfig = session.getIVRConfig();
		Gson gson = new Gson();
		
		Map<String,String> dataMap = new HashMap<String, String>();
		
		//dataMap.put("chNo", "1");
		dataMap.put("callId", session.header.getUcid());
		dataMap.put("dnis", session.header.getDnis());
		dataMap.put("ani", session.header.getAni());

		dataMap.put("station", recDto.getStation());
		dataMap.put("opt1", recDto.getOpt1());
		dataMap.put("opt2", recDto.getOpt2());
		dataMap.put("opt3", recDto.getOpt3());
		dataMap.put("opt4", recDto.getOpt4());
		String json = gson.toJson(dataMap);
		
		try {
			String scheme 	= "http";
			String IP 		= XMLHandler.getXmlStr(ivrConfig, ipAddress, "192.168.217.29");	// default 세팅 안하고 테스트
			int PORT 		= XMLHandler.getXmlInt(ivrConfig, "//REC/PORT", 18080);	// default 세팅 안하고 테스트
			String path 	= XMLHandler.getXmlStr(ivrConfig, "//REC/URL[@type='END']", "/call-server/tag-end-call/common/v2");
	        String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(IP)
	                .port(PORT)
	                .path(path)
	                .toUriString();
			
			HttpPost post = new HttpPost(url);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(json, "UTF-8"));
					
			HttpResult response = HttpRequestSender.sendHttpRequest(
					post, 
					REC_ENCODING, 
					XMLHandler.getXmlInt(ivrConfig, "//REC/CONNTIMEOUT", 3000), 
					XMLHandler.getXmlInt(ivrConfig, "//REC/READTIMEOUT", 5000)
					);

			IVRLog.log(session, RecService.class, "SEND EVT TO REC API END:" + json);
			
			// JSON 파싱
			JsonObject resJson = JsonParser.parseString(response.body).getAsJsonObject();

			String code = resJson.get("code").getAsString();
			String message = resJson.get("message").getAsString();
			String status = resJson.get("status").getAsString();

			recDto.setCode(code);
			recDto.setMessage(message);
			recDto.setStatus(status);

			//응답 데이터
			//status	"응답 상태 (success / error)"
			//code	"응답 코드 (S0000 / E0001/ E0002 / E0003)"
			//message	"응답 내용 (OK / Invalid Parameter / Internal Server Error / Unauthorized IP Address)"

			//이거 쓸지는 고민해보고 
			return new ResponseEntity<>("OK", headers, HttpStatus.OK);			
		} catch (Exception e) {
		
			IVRLog.error(session, RecService.class, "FAILED TO SEND REC [END] : " + e.toString(), e);
			return new ResponseEntity<>("FAILED TO SEND REC [END] : " + e.toString(), headers, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}

	public  ResponseEntity<String> sendRecAPIUpdate(RecDto recDto,String ipAddress) {
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);

		
		IVRSession session = IVRSessionManager.getSession(recDto.getHeader());
		Document ivrConfig = session.getIVRConfig();
		Gson gson = new Gson();
		
		Map<String,String> dataMap = new HashMap<String, String>();
		
		dataMap.put("callId", session.header.getUcid());
		dataMap.put("dnis", session.header.getDnis());
		dataMap.put("ani", session.header.getAni());
		dataMap.put("station", recDto.getStation());
		dataMap.put("overwrite", recDto.getOverwrite());
		dataMap.put("updateOptionNumber", recDto.getUpdateOptionNumber());
		dataMap.put("opt1", recDto.getOpt1());
		dataMap.put("opt2", recDto.getOpt2());
		dataMap.put("opt3", recDto.getOpt3());
		dataMap.put("opt4", recDto.getOpt4());
		dataMap.put("opt5", recDto.getOpt5());
		dataMap.put("opt20", recDto.getOpt20());
		dataMap.put("phoneNumber", recDto.getPhoneNumber());
		
		String json = gson.toJson(dataMap);
		
		try {			
			String scheme 	= "http";
			String ip 		= XMLHandler.getXmlStr(ivrConfig, ipAddress, "192.168.217.29");	// default 세팅 안하고 테스트
			int port 		= XMLHandler.getXmlInt(ivrConfig, "//REC/PORT", 18080);	// default 세팅 안하고 테스트
			String path 	= XMLHandler.getXmlStr(ivrConfig, "//REC/URL[@type='UPDATE']", "/call-server/update-call/key/common/v2");
			
			String url = UriComponentsBuilder.newInstance()
	                .scheme(scheme)
	                .host(ip)
	                .port(port)
	                .path(path)
	                .toUriString();
	                
			HttpPost post = new HttpPost(url);
			 
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(json, "UTF-8"));
					
			HttpResult response = HttpRequestSender.sendHttpRequest(
				post, 
				REC_ENCODING, 
				XMLHandler.getXmlInt(ivrConfig, "//REC/CONNTIMEOUT", 3000), 
				XMLHandler.getXmlInt(ivrConfig, "//REC/READTIMEOUT", 5000)
					);

		//	IVRLog.log(session, RecService.class, "SEND EVT TO REC API UPDATE:" + json);
			
			// JSON 파싱
			JsonObject resJson = JsonParser.parseString(response.body).getAsJsonObject();

			String status = resJson.get("status").getAsString();
			String code = resJson.get("code").getAsString();
			String message = resJson.get("message").getAsString();

			//응답 데이터
			//status	"응답 상태 (success / error)"
			//code	"응답 코드 (S0000 / E0001/ E0002 / E0003)"
			//message	"응답 내용 (OK / Invalid Parameter / Internal Server Error / Unauthorized IP Address)"
			
			recDto.setCode(code);
			recDto.setMessage(message);
			recDto.setStatus(status);
			
		//	IVRLog.log(session, RecService.class, "[sendRecAPIUpdate] recv : " + recDto.toString());
			//이거 쓸지는 고민해보고 
			return new ResponseEntity<>("OK", headers, HttpStatus.OK);
			
		} catch (Exception e) {
		
			IVRLog.error(session, RecService.class, "FAILED TO SEND REC [UPDATE] : " + e.toString(), e);
			return new ResponseEntity<>("FAILED TO SEND REC [UPDATE] : " + e.toString(), headers, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}
	
}
