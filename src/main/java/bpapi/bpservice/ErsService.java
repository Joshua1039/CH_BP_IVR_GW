package bpapi.bpservice;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.w3c.dom.Document;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import bpapi.controller.ErsController;
import bpapi.defaultset.IVRDefault;
import bpapi.dto.ErsDto;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.HttpRequestSender;
import bpapi.util.XMLHandler;

@Service
public class ErsService {

	public static final String ALGORITHM = "AES/CBC/PKCS5Padding";
	public static final String KEY_ALGORITHM = "AES";
	public static final String ALGORITHM2 = "AES";
	    
	// 실제로는 환경변수나 설정파일에서 가져와야 함
	public static final String SECRET_KEY = "01234567890123456789012345678901"; 
	
	public static class ERSLog {

		public String messageId;
		public FileOutputStream out;
		public String logDate;

		public ERSLog(String messageId, String logDate) {
			this.messageId = messageId;
			this.logDate = logDate;
		}
	}
	
	private static Map<String, ERSLog> ersLogMap = new HashMap<>();

	private static String getLocalAddress() {
		try {
			return InetAddress.getLocalHost().getHostAddress();
		} catch (UnknownHostException e) {
			return "localhost";
		}
	}
	
	
	public static ResponseEntity<String> sendEvt(@RequestBody ErsDto ersDto) {
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);

		IVRSession session = IVRSessionManager.getSession(ersDto.getHeader());
		Document ivrConfig = session.getIVRConfig();
		String sysNo = XMLHandler.getXmlStr(ivrConfig, "//IVRSERVER[@IP='" + getLocalAddress() + "']/NUM", IVRDefault.IVR_SERVER_NUM);
		
		Gson gson = new Gson();
		      
		Map<String,String> dataMap = new HashMap<String, String>();

		dataMap.put("sysNo", sysNo);
		dataMap.put("chNo", "1");
		dataMap.put("callId", session.header.getUcid());
		dataMap.put("type", ersDto.get("type")); // 1: 인입 9: 종료
		dataMap.put("dnis", session.header.getDnis());
		dataMap.put("ani", session.header.getAni());
		dataMap.put("timestamp", ersDto.get("timestamp")); //yyyyMMddHHmmss
		
		dataMap.put("userData1", ersDto.get("userData1"));
		dataMap.put("userData2", ersDto.get("userData2"));
		dataMap.put("userData3", ersDto.get("userData3"));
		dataMap.put("userData4", ersDto.get("userData4"));
		dataMap.put("userData5", ersDto.get("userData5"));
		dataMap.put("userData6", ersDto.get("userData6"));
		dataMap.put("userData7", ersDto.get("userData7"));
		dataMap.put("userData8", ersDto.get("userData8"));
		dataMap.put("userData9", ersDto.get("userData9"));
		dataMap.put("userData10", ersDto.get("userData10"));
		
		String ersURL = XMLHandler.getXmlStr(ivrConfig, "//ERS/URL[@type='EVT']", IVRDefault.ERS_URL_EVT);
		String json = gson.toJson(dataMap);
		
		try {
			
//			String header = "!@#$" +
//				      String.format("%4s", "IVR") + 
//				      String.format("%4s", "EVT") + 
//				      String.format("%4s", json.getBytes(ErsController.ERS_ENCODING).length);
			
			String ersDir = XMLHandler.getXmlStr(ivrConfig, "//ERS/PATH", IVRDefault.ERS_LOG_PATH);
			
			writeERSPacket(session, ersDir, "EVT", sysNo, ersDto.get("timestamp").substring(0, 8), aniEncrypt(json));
			
		}catch(Exception e) {
			
			IVRLog.error(session, ErsService.class, "FAILED TO WRITE EVT TO FILE:" + e.toString(), e);
			IVRLog.error(session, ErsService.class, "ERS DATA:" + json);
		}
		
		try {
			
			HttpPost post = new HttpPost(ersURL);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(aniEncrypt(json), ErsController.ERS_ENCODING));
					
			HttpRequestSender.sendHttpRequest(
						post, 
						ErsController.ERS_ENCODING, 
						XMLHandler.getXmlInt(ivrConfig, "//ERS/CONNTIMEOUT", IVRDefault.ERS_CONNTIMEOUT), 
						XMLHandler.getXmlInt(ivrConfig, "//ERS/READTIMEOUT", IVRDefault.ERS_READTIMEOUT));

			IVRLog.log(session, ErsService.class, "SEND EVT TO ERS:" + aniEncrypt(json));
			
			return new ResponseEntity<>("OK", headers, HttpStatus.OK);
			
		} catch (Exception e) {
		
			IVRLog.error(session, ErsService.class, "FAILED TO SEND EVT TO ERS:" + e.toString(), e);
			return new ResponseEntity<>("FAILED TO SEND EVT TO ERS:" + e.toString(), headers, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	public static ResponseEntity<String> sendSvc(@RequestBody ErsDto ersDto) {

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);
		
		IVRSession session = IVRSessionManager.getSession(ersDto.getHeader());
		Document ivrConfig = session.getIVRConfig();
		String sysNo = XMLHandler.getXmlStr(ivrConfig, "//IVRSERVER[@IP='" + getLocalAddress() + "']/NUM", IVRDefault.IVR_SERVER_NUM);
		
		Gson gson = new Gson();
		      
		Map<String,String> dataMap = new HashMap<String, String>();
		
		dataMap.put("sysNo", sysNo);
		dataMap.put("chNo", "1");
		dataMap.put("callId", session.header.getUcid());
		dataMap.put("type", "1");
		dataMap.put("dnis", session.header.getDnis());
		dataMap.put("ani", session.header.getAni());
		dataMap.put("timestamp", ersDto.get("timestamp"));
		dataMap.put("serviceCode", ersDto.get("serviceCode"));	// 이전 servicecode

		dataMap.put("userData1", ersDto.get("userData1"));
		dataMap.put("userData2", ersDto.get("userData2"));
		dataMap.put("userData3", ersDto.get("userData3"));
		dataMap.put("userData4", ersDto.get("userData4"));
		dataMap.put("userData5", ersDto.get("userData5"));
		dataMap.put("userData6", ersDto.get("userData6"));
		dataMap.put("userData7", ersDto.get("userData7"));
		dataMap.put("userData8", ersDto.get("userData8"));
		dataMap.put("userData9", ersDto.get("userData9"));
		dataMap.put("userData10", ersDto.get("userData10"));

		String ersURL = XMLHandler.getXmlStr(ivrConfig, "//ERS/URL[@type='SVC']", IVRDefault.ERS_URL_SVC);
		String json = gson.toJson(dataMap);
		
		try {
			
//			String header = "!@#$" +
//				      String.format("%4s", "IVR") + 
//				      String.format("%4s", "SVC") + 
//				      String.format("%4s", json.getBytes(ErsController.ERS_ENCODING).length);
			
			String ersDir = XMLHandler.getXmlStr(ivrConfig, "//ERS/PATH", IVRDefault.ERS_LOG_PATH);
			
			writeERSPacket(session, ersDir, "SVC", sysNo, ersDto.get("timestamp").substring(0, 8), aniEncrypt(json));
			

		}catch(Exception e) {
			
			IVRLog.error(session, ErsService.class, "FAILED TO WRITE SVC TO FILE:" + e.toString(), e);
			IVRLog.error(session, ErsService.class, "ERS DATA:" + json);
		}
		
		try {
			
			HttpPost post = new HttpPost(ersURL);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(aniEncrypt(json), ErsController.ERS_ENCODING));
					
			HttpRequestSender.sendHttpRequest(
						post, 
						ErsController.ERS_ENCODING, 
						XMLHandler.getXmlInt(ivrConfig, "//ERS/CONNTIMEOUT", IVRDefault.ERS_CONNTIMEOUT), 
						XMLHandler.getXmlInt(ivrConfig, "//ERS/READTIMEOUT", IVRDefault.ERS_READTIMEOUT));

			IVRLog.log(session, ErsService.class, "SEND SVC TO ERS:" + aniEncrypt(json));
			return new ResponseEntity<>("OK", headers, HttpStatus.OK);
			
		} catch (Exception e) {
			
			IVRLog.error(session, ErsService.class, "FAILED TO SEND SVC TO ERS:" + e.toString(), e);
			return new ResponseEntity<>("FAILED TO SEND SVC TO ERS:" + e.toString(), headers, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	public static ResponseEntity<String> sendCall(@RequestBody ErsDto ersDto) {
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);

		IVRSession session = IVRSessionManager.getSession(ersDto.getHeader());
		Document ivrConfig = session.getIVRConfig();
		String sysNo = XMLHandler.getXmlStr(ivrConfig, "//IVRSERVER[@IP='" + getLocalAddress() + "']/NUM", IVRDefault.IVR_SERVER_NUM);
		
		Gson gson = new Gson();
		      
		Map<String,String> dataMap = new HashMap<String, String>();
		
		dataMap.put("sysNo", sysNo);
		dataMap.put("chNo", "1");
		dataMap.put("callId", session.header.getUcid());
		dataMap.put("type", "1"); // 1: 인입
		dataMap.put("dnis", session.header.getDnis());
		dataMap.put("ani", session.header.getAni());
		
		dataMap.put("reqAgt", ersDto.get("reqAgt")); // 0: 상담사연결요청 있음, 1:상담사연결요청 없음 
		dataMap.put("lastSvc", ersDto.get("lastSvc"));
		dataMap.put("startDate", ersDto.get("startDate"));
		dataMap.put("endDate", ersDto.get("endDate"));
		
		/*
		dataMap.put("reqAgt", 1)); // 0: 상담사연결요청 있음, 1:상담사연결요청 없음 
		dataMap.put("lastSvc", "");
		dataMap.put("startDate","");
		dataMap.put("endDate", 보낼때시간);
		 */
		dataMap.put("routeNo", ""); // 
		
		dataMap.put("userData1", ersDto.get("userData1"));
		dataMap.put("userData2", ersDto.get("userData2"));
		dataMap.put("userData3", ersDto.get("userData3"));
		dataMap.put("userData4", ersDto.get("userData4"));
		dataMap.put("userData5", ersDto.get("userData5"));
		dataMap.put("userData6", ersDto.get("userData6"));
		dataMap.put("userData7", ersDto.get("userData7"));
		dataMap.put("userData8", ersDto.get("userData8"));
		dataMap.put("userData9", ersDto.get("userData9"));
		dataMap.put("userData10", ersDto.get("userData10"));

		String ersURL = XMLHandler.getXmlStr(ivrConfig, "//ERS/URL[@type='CALL']", IVRDefault.ERS_URL_CALL);
		String json = gson.toJson(dataMap);
		
		try {
			
//			String header = "!@#$" +
//				      String.format("%4s", "IVR") + 
//				      String.format("%4s", "CALL") + 
//				      String.format("%4s", json.getBytes(ErsController.ERS_ENCODING).length);
			
			String ersDir = XMLHandler.getXmlStr(ivrConfig, "//ERS/PATH", IVRDefault.ERS_LOG_PATH);
			
			writeERSPacket(session, ersDir, "CALL", sysNo, ersDto.get("startDate").substring(0, 8), aniEncrypt(json));
			
		}catch(Exception e) {

			IVRLog.error(session, ErsService.class, "FAILED TO WRITE CALL TO FILE:" + e.toString(), e);
			IVRLog.error(session, ErsService.class, "ERS DATA:" + json);
		
//			voiceware.libttsapi a;
		}

		try {
			
			HttpPost post = new HttpPost(ersURL);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(aniEncrypt(json), ErsController.ERS_ENCODING));
					
			HttpRequestSender.sendHttpRequest(
						post, 
						ErsController.ERS_ENCODING, 
						XMLHandler.getXmlInt(ivrConfig, "//ERS/CONNTIMEOUT", IVRDefault.ERS_CONNTIMEOUT), 
						XMLHandler.getXmlInt(ivrConfig, "//ERS/READTIMEOUT", IVRDefault.ERS_READTIMEOUT));

			IVRLog.log(session, ErsService.class, "SEND CALL TO ERS:" + aniEncrypt(json));
			return new ResponseEntity<>("OK", headers, HttpStatus.OK);
			
		} catch (Exception e) {

			IVRLog.error(session, ErsService.class, "FAILED TO SEND CALL TO ERS:" + e.toString(), e);
			return new ResponseEntity<>("FAILED TO SEND CALL TO ERS:" + e.toString(), headers, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	private synchronized static void writeERSPacket(IVRSession session, String ersDirStr, String ersId, String sysNo, String time, String data) throws IOException, ParseException {
		
		String fileName = "IVR" + ersId + "_" + sysNo + "_" + time + ".log";
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
		Date logDate = dateFormat.parse(time);
		
		Calendar cal = Calendar.getInstance();
		cal.setTime(logDate);
		
		int year = cal.get(Calendar.YEAR);
		int month = cal.get(Calendar.MONTH) + 1;
		
		File ersDir = new File(ersDirStr, year + String.format("%02d", month));
		
		if(ersDir.exists() == false) {
			ersDir.mkdirs();
		}
		
		File ersPath = new File(ersDir, fileName);
		
		if(data.endsWith("\n") == false) {
			data += "\n";
		}
		
		ERSLog ersLog = ersLogMap.get(ersId);
		
		if(ersLog == null) {
			ersLog = new ERSLog(ersId, time);
			ersLogMap.put(ersId, ersLog);
		}
		
		if(ersLog.logDate.equals(time) == false) {
			
			if(ersLog.out != null) {
				try { ersLog.out.close(); } catch(Exception ignore) {}
			}
			
			ersLog.out = null;
			ersLog.logDate = time;
		}
		
		if(ersLog.out == null) {
			try {
				ersLog.out = new FileOutputStream(ersPath, true);
			}catch(Exception e) {
				IVRLog.error(session, ErsController.class, "CANNOT OPEN ERS LOG FILE " + ersPath.getAbsolutePath(), e);
				IVRLog.error(session, ErsController.class, "ERS DATA:" + data);
			}
		}
		
		IVRLog.log(session, ErsController.class, "WRITE ERS:" + ersPath.getAbsolutePath() + ", file Stream ID : " + ersLog.out);
		
		try {
			
			ersLog.out.write(data.getBytes(ErsController.ERS_ENCODING));
			ersLog.out.flush();
			
		}catch(IOException e) {
			
			try { 
				ersLog.out.close();
				ersLog.out = null;
			} catch(Exception ignore) {
				// ignore...
			}finally {
				ersLog.out = null;
			}
			
			IVRLog.error(session, ErsController.class, "CANNOT OPEN ERS LOG FILE " + ersPath.getAbsolutePath(), e);
			IVRLog.error(session, ErsController.class, "ERS DATA:" + data);
			
			throw e;
		}
	}
	

	public static String encrypt(String value) {
		try {
			SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY.getBytes(), ALGORITHM2);
			Cipher cipher = Cipher.getInstance(ALGORITHM2);
			cipher.init(Cipher.ENCRYPT_MODE,secretKey);
			byte[] encryptedBytes = cipher.doFinal(value.getBytes());
			//System.out.println("평문:[" + value + "] 암호화:" + Base64.getEncoder().encodeToString(encryptedBytes));
			
			return Base64.getEncoder().encodeToString(encryptedBytes);
			
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		
		return null;
	
	}

	  // 테스트
	  public static void main(String[] args) {
	      String originalText = "123456";
	      
	      System.out.println("=== 랜덤 IV 방식 (권장) ===");
	      System.out.println("원본: " + originalText);
	      
	      // 암호화 (매번 다른 결과)
	      String encrypted1 = encrypt(originalText);
	      System.out.println("암호화1: " + encrypted1);
	      
	      
	      String jsonString = "{\"callId\":\"F0637FCE-EB22-4D5D-B535-58A59BF8939D\",\"sysNo\":\"2000\",\"chNo\":\"1\",\"userData4\":\"\",\"userData3\":\"\",\"userData2\":\"\",\"userData1\":\"\",\"type\":\"9\",\"userData9\":\"\",\"userData8\":\"\",\"userData7\":\"\",\"userData6\":\"\",\"userData10\":\"\",\"userData5\":\"\",\"dnis\":\"0000\",\"ani\":\"0109999999\",\"timestamp\":\"20251110193303\"}";

	        String ani = null;
	        String keyPattern = "\"ani\":\"";
	        
	        // 1. "ani" 키의 시작 위치를 찾습니다.
	        int startIndex = jsonString.indexOf(keyPattern);
	        int valueStart = 0;
	        int valueEnd = 0;
	        if (startIndex != -1) {
	             valueStart = startIndex + keyPattern.length();
	            
	            // 2. 값의 끝을 나타내는 다음 큰따옴표(quotation mark)의 위치를 찾습니다.
	             valueEnd = jsonString.indexOf("\"", valueStart);
	            
	            if (valueEnd != -1) {
	                // 3. 찾은 시작과 끝 인덱스로 문자열을 잘라 ani 값을 추출합니다.
	                ani = jsonString.substring(valueStart, valueEnd);
	            }
	        }

	        if (ani != null) {
	            // 4. 추출된 값을 함수에 태워 새로운 값을 얻습니다.
	            String newAni = updateAniValue(ani);
	            
	            // 5. 원본 JSON 문자열에서 값을 교체하여 새 JSON 문자열을 만듭니다.
	            String updatedJsonString = jsonString.substring(0, valueStart) + 
	                                       newAni + 
	                                       jsonString.substring(valueEnd);

	        //    System.out.println("원본 ANI: " + ani);
	        //    System.out.println("새 ANI: " + newAni);
	        //    System.out.println("수정된 JSON:\n" + updatedJsonString);
	        } else {
	            System.err.println("'ani' 값을 추출할 수 없습니다. JSON 형식을 확인하세요.");
	        }
	      
	      
	  }
	  
	  
	  public static String aniEncrypt(String data) {

	        String ani = null;
	        String keyPattern = "\"ani\":\"";
	        
	        // 1. "ani" 키의 시작 위치를 찾습니다.
	        int startIndex = data.indexOf(keyPattern);
	        int valueStart = 0;
	        int valueEnd = 0;
	        if (startIndex != -1) {
	             valueStart = startIndex + keyPattern.length();
	            
	            // 2. 값의 끝을 나타내는 다음 큰따옴표(quotation mark)의 위치를 찾습니다.
	             valueEnd = data.indexOf("\"", valueStart);
	            
	            if (valueEnd != -1) {
	                // 3. 찾은 시작과 끝 인덱스로 문자열을 잘라 ani 값을 추출합니다.
	                ani = data.substring(valueStart, valueEnd);
	            }
	        }

	        if (ani != null) {
	            // 4. 추출된 값을 함수에 태워 새로운 값을 얻습니다.
	            String newAni = updateAniValue(ani);
	            
	            // 5. 원본 JSON 문자열에서 값을 교체하여 새 JSON 문자열을 만듭니다.
	            String updatedJsonString = data.substring(0, valueStart) + 
	                                       newAni + 
	                                       data.substring(valueEnd);

	           // System.out.println("원본 ANI: " + ani);
	          //  System.out.println("새 ANI: " + newAni);
	          //  System.out.println("수정된 JSON:\n" + updatedJsonString);
	            return updatedJsonString;
	        } else {
	            System.err.println("'ani' 값을 추출할 수 없습니다. JSON 형식을 확인하세요.");
	        }
	        return data;
	  }
	  
	// 추출한 문자열을 처리할 특정 함수
	    public static String updateAniValue(String originalAni) {
	        // 예시: 값 처리 후 반환
	        return encrypt(originalAni); 
	    }
}

