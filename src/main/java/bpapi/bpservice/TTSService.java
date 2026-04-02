package bpapi.bpservice;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;

import org.apache.commons.lang.StringEscapeUtils;
import bpapi.dto.TTSDto;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.tts.TTSBrand;
import bpapi.tts.TTSConfig;
import bpapi.tts.TTSServer;
import bpapi.util.BPutil;

import voiceware.libttsapi;

public class TTSService {
	
	private static final String TTS_PREFIX = "tts/";
	
	/**
	 * TTS 만들기
	 * @param responseDto
	 * @return
	 */
	@SuppressWarnings("unused")
	public static void getTTSFile(TTSDto ttsDto) {
		
		IVRSession session = IVRSessionManager.getSession(ttsDto.getHeader());
		
        String ttsMent = ttsDto.getTtsMent();
        int mentSpeed = Integer.parseInt(ttsDto.getMentSpeed());
        
//		IVRLog.log(session, TTSService.class, "TTS RESULT START :" + ttsDto.toJson());
		
		TTSConfig ttsConfig = IVRSessionManager.getSession(ttsDto.getHeader()).getTTSConfig();
		
	//	IVRLog.log(session, TTSService.class, "[TTSCONFIG]" + ttsConfig);
		
		if (ttsConfig.brand == TTSBrand.VOICEWARE) {
			getTTSFile_VOICEWARE(ttsDto, ttsConfig);
		} else {
//			getTTSFile_DIOTTS(ttsMent, mentSpeed);
		}
	}

	private static void getTTSFile_VOICEWARE(TTSDto ttsDto, TTSConfig ttsConfig) {
		
		IVRSession session = IVRSessionManager.getSession(ttsDto.getHeader());
		
	//	IVRLog.log(session, TTSService.class, "TTS RESULT START :" + ttsDto.getTtsMent());

			// 입력받은 개인정보 암호화 
		IVRLog.log(session, TTSService.class, " TTS안내 데이터 UNSCAPED[" + BPutil.maskPrivacyInfo(ttsDto.getTtsMent(),ttsDto) + "]");
			
		String ttsMent = StringEscapeUtils.unescapeHtml(ttsDto.getTtsMent());
		
		int mentSpeed = 90;
		
		try {
			mentSpeed = Integer.parseInt(ttsDto.getMentSpeed());
		}catch(Exception ignore) {}
		
		if (ttsMent.length() > 0) {
			ttsMent = ttsMent.trim();
		} else {
			ttsDto.setRet(-1);
		}
		File ttsDir = new File(ttsConfig.path);		// 수정
//		File ttsDir = new File(BPutil.getRootDirectory(), TTS_PATH);
		
		if(ttsDir.exists() == false) {
			ttsDir.mkdirs();
		}

		String fileName = "TTS_" + ttsDto.getHeader().getUcid() + "_" + BPutil.getDate("HHmmssSSS") + "_" + BPutil.getRandomValue() + ".wav";
		File filePath = new File(ttsDir, fileName);  
	      
		libttsapi TTS = new libttsapi();
		TTS.SetConnectTimeout(ttsConfig.connTimeout);
		TTS.SetTimeout(ttsConfig.readTimeout);

		int result = 0;
		
		for(int i = 0; i < ttsConfig.serverList.size(); i++) {
			
			try {

				TTSServer server = ttsConfig.serverList.get(i);

				//########테스트 코드 
			  //  long startTime = System.currentTimeMillis();
		        //########
				
				result = TTS.ttsRequestBufferEx(
						server.ip, 
						server.getIntPort(), 
						ttsMent, 
						ttsConfig.voiceDB, 		// TTS_VOICE_DB, 10 헤련
						ttsConfig.format, 				// VOICE_FORMAT 13,
						libttsapi.TEXT_SSML, 	// ttsConfig.charset, // TEXT FORMAT, CHARSET, EUC-KR
						ttsConfig.volume, 
						mentSpeed, 
						ttsConfig.pitch, 
						libttsapi.FALSE, // DICT NUM
						libttsapi.TRUE, // 1, FIRST
						libttsapi.TRUE); // 
				
				IVRLog.log(session, TTSService.class, "TTS SUCCESS RESULT=" + result);

				if (result == 1) {
					
			        //###############테스트코드 [3] 종료 시간 기록 (ms 단위)
			    //    long endTime = System.currentTimeMillis();
			    //    long duration = endTime - startTime;
				//	IVRLog.log(session, TTSService.class, "########TTS ucid : ["+ttsDto.getHeader().getUcid()+"] TTS연동 최종 걸린 시간: " + duration + "밀리초 (ms)]");
					//#################
					
					break;
				}

			} catch (IOException e) {
				IVRLog.error(session, TTSService.class, e.toString(), e);
				ttsDto.setRet(-1);
			}
		}

		if (result == 1) {
			
			BPutil.writeBytesToFile(ttsDto.getHeader(), filePath.getAbsolutePath(), TTS.szVoiceData, TTS.nVoiceLength);
			IVRLog.log(session, TTSService.class, "SUCCESS :" + filePath.getAbsolutePath());
			ttsDto.setRet(0);
			ttsDto.setFileName(TTS_PREFIX + fileName);

//			session.ttsList.add(filePath);											// 박종선 추가 20250801
			session.insertTTS(filePath);// 박종선 추가 20250806
		}else { 
			IVRLog.log(session, TTSService.class, "TTS FAIL RESULT=" + result  );
			ttsDto.setRet(result);
		}
	}
	
	@SuppressWarnings("unused")
	private static String getTTSTag_DIOTTS(String ment, String tag) {
		
		if(tag.equals("date")) {
			
			ment = "<date>" + ment + "</date>";
			
		}else if(tag == "time") {
			
			ment = timeTag_DIOTTS(ment);
			
		}else if(tag.equals("account")) {
			
			ment = accountTag_DIOTTS(ment);
			
		}else if(tag.equals("money")) {
			
			if(ment.trim().length() == 0) {
				ment = "0";
			}else if (ment.contains(".")) {
				ment = ment.substring(0, ment.indexOf("."));
			}
			
			ment = moneyTag_DIOTTS(ment);
			
		}else if(tag.equals("card")) {
			
			ment = cardTag_DIOTTS(ment);
			
		}else if(tag.equals("phone")) {
			
			ment = "<digit>" + ment + "</digit>";
			
		}else if(tag.equals("name")) {
			
			ment = nameTag_DIOTTS(ment);
			
		}else if(tag.equals("number")) {
			
			if(ment.trim().length() == 0) {
				ment = "0";
			}
			
			int index = ment.indexOf(".");
			
			if(index > 0) {
				
				try {
				
					ment = String.valueOf(Double.parseDouble(ment));
					index = ment.indexOf(".");
					
					String floatingDigits = ment.substring(index + 1);
					
					long floatingValue = Long.parseLong(floatingDigits);
					
					if(floatingValue == 0) {
						
						ment = ment.substring(0, index);
					
					}else {
						
						floatingDigits = String.valueOf(floatingValue);
						
						if(floatingDigits.length() > 2) {
							ment = ment.substring(0, index) + "." + floatingDigits.substring(0, 2);
						}
					}
					
				}catch(Exception e) {}
			}
			
			ment = "<number>" + ment + "</number>";			
			
		}else if(tag.equals("digit")) {
			
			if(ment.trim().length() == 0) {
				ment = "0";
			}
			
			ment = "<digit>" + ment + "</digit>";
			
		}else if(tag.equals("email")) {
			
			ment = emailTag_DIOTTS(ment);			
		}
		
		return ment;
	}
	
	@SuppressWarnings("unused")
	private static String getTTSTag_VOICEWARE(String ment, String tag) {
		
		if(tag.equals("date")) { // yyyyMMdd
			
			ment = dateTag_VOICEWARE(ment);
			
		}else if(tag.equals("time")) { // HHmm, HHmmss
			
			ment = timeTag_VOICEWARE(ment);
			
		}else if(tag.equals("account")) {
			
			ment = accountTag_VOICEWARE(ment);
			
		}else if(tag.equals("money")) {
			
			if(ment.trim().length() == 0) {
				ment = "0";
			}else if (ment.contains(".")) {
				ment = ment.substring(0, ment.indexOf("."));
			}
			
			ment = moneyTag_VOICEWARE(ment);
			
		}else if(tag.equals("card")) {
			
			ment = cardTag_VOICEWARE(ment);
			
		}else if(tag.equals("phone")) {
			
			ment = phoneTag_VOICEWARE(ment);
			
		}else if(tag.equals("name")) {
			
			ment = nameTag_VOICEWARE(ment);
			
		}else if(tag.equals("number")) {
			
			if(ment.trim().length() == 0) {
				ment = "0";
			}
			
			int index = ment.indexOf(".");
			
			if(index > 0) {
				
				try {
				
					ment = String.valueOf(Double.parseDouble(ment));
					index = ment.indexOf(".");
					
					String floatingDigits = ment.substring(index + 1);
					
					long floatingValue = Long.parseLong(floatingDigits);
					
					if(floatingValue == 0) {
						
						ment = ment.substring(0, index);
					
					}else {
						
						floatingDigits = String.valueOf(floatingValue);
						
						if(floatingDigits.length() > 2) {
							ment = ment.substring(0, index) + "." + floatingDigits.substring(0, 2);
						}
					}
					
				}catch(Exception e) {}
			}
			
			ment = numberTag_VOICEWARE(ment);			
			
		}else if(tag.equals("digit")) {
			
			if(ment.trim().length() == 0) {
				ment = "0";
			}
			
			ment = digitTag_VOICEWARE(ment);;
			
		}else if(tag.equals("email")) {
			
			ment = emailTag_VOICEWARE(ment);			
		}
		
		return ment;
	}
	
	private static String emailTag_DIOTTS(String email) {
		
		int index = email.indexOf("@");
		String tts;
		
		if(index != -1) {
			
			tts = "<speed=\"85\"><syll>" + email.substring(0,index) + "</syll>" + "골뱅이 <syll>" + email.substring(index + 1)+ "</syll></speed>";
		
		}else {
			
			tts = "<speed=\"85\"><syll>" + email + "</syll></speed>";
		}
		
		return tts;
	}
	
	private static String emailTag_VOICEWARE(String email) {
		
		return "<say-as interpret-as=\"characters\" format=\"email\" detail=\"slow\">" + email + "</say-as>";
	}
	
	// yyyyMMdd
	public static String dateTag_VOICEWARE(String date) {
		return dateTag_VOICEWARE(date, "ymd");
	}
	
	private static String dateTag_VOICEWARE(String date, String format) {
		
		return "<say-as interpret-as=\"date\" format=\"" + format + "\" detail=\"slow\">" + date + "</say-as>";
	}
	
	private static String timeTag_DIOTTS(String time) {
		
		String tts;
		
		if(time.length() == 4) {
		
			String hh = time.substring(0, 2);
			String mm = time.substring(2, 4);
			tts = "<time format=\"hhmm24\">" + hh + mm + "</time>";
		
		}else if(time.length() == 3) {
			
			String hh = "0" + time.substring(0, 1);
			String mm = time.substring(1, 3);
			tts = "<time format=\"hhmm24\">" + hh + mm + "</time>";
			
		}else {
			
			String hh = time.substring(0, 2);
			String mm = time.substring(2, 4);
			String ss = time.substring(4, 6);
			tts = "<time format=\"hhmmss24\">" + hh + mm + ss + "</time>";
		}
		
		return tts;
	}
	
	private static String timeTag_VOICEWARE(String time) {
		
		String tts;
		
		if(time.length() == 4) {
		
			String hh = time.substring(0, 2);
			String mm = time.substring(2, 4);
			tts = "<say-as interpret-as=\"time\" format=\"hm24\">" + hh + mm + "</say-as>";
		
		}else if(time.length() == 3) {
			
			String hh = "0" + time.substring(0, 1);
			String mm = time.substring(1, 3);
			tts = "<say-as interpret-as=\"time\" format=\"hm24\">" + hh + mm + "</say-as>";
			
		}else {
			
			String hh = time.substring(0, 2);
			String mm = time.substring(2, 4);
			String ss = time.substring(4, 6);
			tts = "<say-as interpret-as=\"time\" format=\"hm24\">" + hh + mm + ss + "</say-as>";
		}
		
		return tts;
	}
	
	private static String accountTag_DIOTTS(String account) {
		
		account = account.trim();
		int length = account.length();
		int lastSize = length - 8;
		String lastSizeStr = "" + lastSize;
		String tts = "";
		
		if (length == 11) {
			tts = "<digit=\"326\">" + account + "</digit>";
		} else if (length == 14) {
			tts = "<digit=\"3443\">" + account + "</digit>";
		} else if (length < 8) {
			tts = "<digit=\"4" + String.format("%d", length - 4) + "\">" + account + "</digit>";
		} else {
			tts = "<digit=\"44" + lastSizeStr + "\">" + account + "</digit>";
		}
		
		return tts;
	}
	
	private static String accountTag_VOICEWARE(String account) {
		
		account = account.trim();
		String tts = "";
		tts = "<say-as interpret-as=\"vxml:digits\">" + account + "</say-as>";
		return tts;
	}
	
	private static String moneyTag_DIOTTS(String money) {
		
		if(money.startsWith("+") || money.startsWith("-")) {
			money = money.substring(1);
		}
		
		long moneyLong = Long.valueOf(money);
		
		return "<money>" + moneyLong + "</money>원";
		
	}
	
	private static String moneyTag_VOICEWARE(String money) {
		
		if(money.contains(",")) {
			money = money.replaceAll(",", "");
		}
		
		if(money.startsWith("+") || money.startsWith("-")) {
			money = money.substring(1);
		}
		
		long moneyLong = Long.valueOf(money);
		
		//return "<vtml_sayas interpret-as=\"vtml:number\">" + moneyLong + "</vtml_sayas>원";
		return "<say-as interpret-as=\"vxml:currency\">" + moneyLong + "</say-as>원";
		
	}
	
	private static String numberTag_VOICEWARE(String number) {
		
		if(number.startsWith("+") || number.startsWith("-")) {
			number = number.substring(1);
		}
		
		long moneyLong = Long.valueOf(number);
		
		//return "<vtml_sayas interpret-as=\"vtml:number\">" + moneyLong + "</vtml_sayas>";
		return "<say-as interpret-as=\"vtml:number\">" + moneyLong + "</say-as>";
		
	}
	
	private static String cardTag_DIOTTS(String card) {
		
		return "<digit=\"4444\">" + card + "</digit>";
	}
	
	private static String cardTag_VOICEWARE(String card) {
		
		return "<say-as interpret-as=\"vxml:digits\">" + card + "</say-as>";
	}

	private static String nameTag_DIOTTS(String name) {
		
		String temp = name.trim();
		temp = temp.replaceAll("\\(", "");
		temp = temp.replaceAll("\\)", "");
		
		return "<isyll>" + temp + "</isyll>";
	}
	
	private static String nameTag_VOICEWARE(String name) {
		
		return "<say-as interpret-as=\"characters\" format=\"characters\" detail=\"slow\">" + name + "</say-as>";
	}
	
	private static String digitTag_VOICEWARE(String digit) {
		
		return "<say-as interpret-as=\"vtml:number\" format=\"digit\" detail=\"slow\">" + digit + "</say-as>";
	}
	
	private static String phoneTag_VOICEWARE(String phoneNo) {
		if(phoneNo.contains("-")) {
			phoneNo = phoneNo.replaceAll("-", "");
		}
		if(phoneNo.length() == 11) {
			return "<say-as interpret-as=\"vtml:number\" format=\"phone\" detail=\"3 4 4\">" + phoneNo + "</say-as>";
		}else if (phoneNo.startsWith("02")) {
			if(phoneNo.length() == 9) {
				return "<say-as interpret-as=\"vtml:number\" format=\"phone\" detail=\"2 4 4\">" + phoneNo + "</say-as>";
			}else {
				return "<say-as interpret-as=\"vtml:number\" format=\"phone\" detail=\"2 3 4\">" + phoneNo + "</say-as>";
			}
		}else if (phoneNo.length() == 10) {
			return "<say-as interpret-as=\"vtml:number\" format=\"phone\" detail=\"3 3 4\">" + phoneNo + "</say-as>";
		}else {
			return "<say-as interpret-as=\"vtml:number\" format=\"phone\" detail=\"slow\">" + phoneNo + "</say-as>";
		}
	}
	
	// 해당 TTS 사용하지 않아 개발 안함
	private static String getTTSFile_DIOTTS(String ttsMent, int mentSpeed) {
		return "C:/wav/diotts_" + mentSpeed + "_" + ttsMent + ".wav";
	}
	
	
	
}

