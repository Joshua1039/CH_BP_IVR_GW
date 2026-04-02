package bpapi.bpservice;

import java.io.File;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;

import bpapi.common.MentListStore;
import bpapi.common.XMLDataStore;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.util.BPutil;

@Service
public class MentURLPlayService {
	
    private static final String PROJECT_ROOT_PATH	 = BPutil.getRootDirectory(); 		// XML 파일이 저장된 경로 (conf 파일 경로)
    private static final String WAV_FILE_PATH		 = PROJECT_ROOT_PATH + "/wav/"; 	// XML 파일이 저장된 경로 (conf 파일 경로)
    private static final String CONFIG_FILE_PATH = PROJECT_ROOT_PATH + "/conf/";	// XML 파일이 저장된 경로 (conf 파일 경로)

    
    // Session 존재 로직
    public ResponseEntity<Resource> playWavFile(IVRSession session, String filename){
    	
    	File file = new File(WAV_FILE_PATH, filename);

    	if(!file.exists()) {
        	IVRLog.error(session, getClass(), "ment File 이 없습니다. : "  + WAV_FILE_PATH + filename);
    		return ResponseEntity.notFound().build();
    	}
    	
    	if(!file.isFile()) {
        	IVRLog.error(session, getClass(), "ment File 파일이 아닙니다. : "  + WAV_FILE_PATH + filename);
    		return ResponseEntity.notFound().build();
    	}
    	
    	if(file.isDirectory()) {
        	IVRLog.error(session, getClass(), "ment File 이 디렉토리입니다. : "  + WAV_FILE_PATH + filename);
    		return ResponseEntity.notFound().build();
    	}
    	
    	if(!filename.toLowerCase().endsWith(".wav")) {		// 지원가능 멘트 파일 확장자 추가해주세요
        	IVRLog.error(session, getClass(), "지원하지 않는 파일 확장자입니다. : "  + WAV_FILE_PATH + filename);
    		return ResponseEntity.notFound().build();
    	}
    	
    	if(!file.getAbsolutePath().contains("/wav/tts")) {
        	getMentLog(session, filename);
    	}

    	Resource resource = new FileSystemResource(file);
    	
    	return ResponseEntity.ok()
    			.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
    			.contentType(MediaType.parseMediaType("audio/wav"))
    			.body(resource);
    }
    
    
    // Session 미존재 로직
    public ResponseEntity<Resource> playWavFile(String filename){
    	
    	File file = new File(WAV_FILE_PATH, filename);

    	if(!file.exists()) {
        	IVRLog.error(getClass(), "ment File 이 없습니다. : "  + WAV_FILE_PATH + filename);
    		return ResponseEntity.notFound().build();
    	}
    	
    	if(!file.isFile()) {
        	IVRLog.error(getClass(), "ment File 파일이 아닙니다. : "  + WAV_FILE_PATH + filename);
    		return ResponseEntity.notFound().build();
    	}
    	
    	if(file.isDirectory()) {
        	IVRLog.error(getClass(), "ment File 이 디렉토리입니다. : "  + WAV_FILE_PATH + filename);
    		return ResponseEntity.notFound().build();
    	}
    	
    	if(!filename.toLowerCase().endsWith(".wav")) {		// 지원가능 멘트 파일 확장자 추가해주세요
        	IVRLog.error(getClass(), "지원하지 않는 파일 확장자입니다. : "  + WAV_FILE_PATH + filename);
    		return ResponseEntity.notFound().build();
    	}

    	Resource resource = new FileSystemResource(file);
    	
    	return ResponseEntity.ok()
    			.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
    			.contentType(MediaType.parseMediaType("audio/wav"))
    			.body(resource);
    }
    
    
    
	public void getMentLog(IVRSession session, String fileName) {
		
		fileName = fileName.split(".wav")[0];	//.wav 삭제
   
		// MentListStore 메모리 검색

		if(MentListStore.getMapLength() == 0) {
			String xmlName = "MENTLIST";

			Document xmlData = XMLDataStore.getData(xmlName);
			if(xmlData == null) {
				File xmlFile = new File(CONFIG_FILE_PATH, xmlName + ".xml");
				BPutil.openXML(xmlFile, xmlName);
			}

			xmlData = XMLDataStore.getData(xmlName);
			if (xmlData == null) {
				IVRLog.log(session, getClass(), "MENTLIST.xml 파일이 없습니다.");
				return;
			}
		}
		
		String message = MentListStore.getData(fileName);
		if(message == null || "".equals(message)) {
			IVRLog.log(session, getClass(), "MENTLIST.xml 에 해당 멘트가 설정되어 있지 않습니다. : " + fileName);
		}else {
			IVRLog.log(session, getClass(), "[멘트] " + message);
		}
		
    }

}
