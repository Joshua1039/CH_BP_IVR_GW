package bpapi.bpservice.ksc5601;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

public class TestMain {
 
	public static void  main(String[] args){
		System.out.println("START");
		
		/*
		 * 	public static final int HANGLE = 1;
	public static final int MONEY = 2;
	public static final int DATE_YYYY = 3;
	public static final int DATE_YYYYMMDD = 4;
	public static final int DATE_MMDD = 5;
	public static final int DATE_YY = 6;
	public static final int DATE_MM = 7;
	public static final int DATE_DD = 8;
	public static final int TIME_HHMMSS = 9;
	public static final int TIME_HHMM = 10;
	public static final int DIGIT = 11;
	public static final int COUNT_HAN = 12;
	public static final int COUNT_GAE = 13;
	public static final int COUNT_NUMBER = 14;
	public static final int COUNT_PERCENT = 15;
	public static final int DATE_YYYYMM = 16;	
	public static final int ADDRESS = 17;
		 */
		int inType = 11;
		String ment = "010111222";
		String playStr = "";
		
		ArrayList<String> playList;
		try {
			playList = stringToKSC5601List.playVoice(inType,ment);
			
		        
//			Map<String, Object> map = new HashMap<>();
//	        map.put("ttsment", playList);
//	        
//			ObjectMapper objectMapper = new ObjectMapper();
//	        String json = objectMapper.writeValueAsString(map);
//			
	        
	        
	        
			ObjectMapper objectMapper = new ObjectMapper();
	        String json = objectMapper.writeValueAsString(playList);
	        
			
			System.out.println(json);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
				
				
				
				
	}
}
