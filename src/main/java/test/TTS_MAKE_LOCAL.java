package test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import bpapi.bpservice.TTSService;
import bpapi.log.IVRLog;
import bpapi.util.BPutil;
import voiceware.libttsapi;

public class TTS_MAKE_LOCAL {
	public static void main(String[] args) {
		
        
        // 2. 생성할 파일명과 멘트 리스트 (형님이 수동으로 관리)
        Map<String, String> ttsTasks = new LinkedHashMap<>();
        ttsTasks.put("ment_01.wav", "안녕하세요. ARPLab 서비스 안내입니다.");
        ttsTasks.put("ment_02.wav", "상담원을 연결 중이니 잠시만 기다려주세요.");
        ttsTasks.put("ment_03.wav", "죄송합니다. 현재는 업무 시간이 아닙니다.");
        for (Map.Entry<String, String> task : ttsTasks.entrySet()) {
            String fileName = task.getKey();
            String ttsMent = task.getValue();
        int result = 0;
        
        
    	File filePath = new File("D:\\ment", fileName);  

        System.out.println("======= TTS 배치 생성 시작 =======");


            
            libttsapi TTS = new libttsapi();
            try {
                // 3. TTS 엔진 요청 (이미지 파라미터 팩트 기반 매핑)
                // 결과값이 byte[] 라고 가정 (BufferEx이므로)
		        //########
            	
				
				result = TTS.ttsRequestFileEx(
						"127.0.0.1", 
						7000, 
						ttsMent, 
						"14", 		// TTS_VOICE_DB, 10 헤련
						"13", 				// VOICE_FORMAT 13,
						libttsapi.TEXT_SSML, 	// ttsConfig.charset, // TEXT FORMAT, CHARSET, EUC-KR
						100, 
						90, 
						100, 
						libttsapi.FALSE, // DICT NUM
						libttsapi.TRUE, // 1, FIRST
						libttsapi.TRUE); // 
				
				
				
	        	if (result == 1) {
	        		File outputFile = null;
	        		FileOutputStream out = null;
	        		System.out.println("TTS성공 ");

	    			try {
	    				outputFile = new File(filePath.getAbsolutePath());
	    				out = new FileOutputStream(outputFile);
	    				out.write(TTS.szVoiceData, 0, TTS.nVoiceLength);
	    				out.close();

	    			} catch (IOException e) {
	    				System.out.println( e.toString());
	    				

	    			} finally {
	    				if (out != null) {
	    					try {
	    						out.close();
	    					} catch (IOException e) {
	    						return;
	    					}
	    				}
	    			}
	    			
	    		}else { 
	    			System.out.println( "TTS FAIL RESULT=" + result  );
	    		}

            } catch (Exception e) {
                System.err.println("[에러] " + fileName + " 처리 중 오류: " + e.getMessage());
            }
        
            

        	
        }
        
	
	}
}
