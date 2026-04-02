package bpapi.session;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;

import bpapi.defaultset.IVRDefault;
import bpapi.dto.HeaderDto;
import bpapi.log.IVRLog;
import bpapi.log.LogContext;
import bpapi.tts.TTSConfig;

public class IVRSession {
	
	public final HeaderDto header;

	private static final int MAX_TTS_FILES_LIST = IVRDefault.SESSION_MAX_TTS_FILES_COUNT;
	
	public Map<String, Object> dataMap = new HashMap<>();
	
	public List<File> ttsList = new ArrayList<>();	// 박종선 추가 20250801
	
	private long lastAccessTime;
	
	private String makeSessionTime;
	
	
	// 박종선 추가 20250801
	public void deleteTTS() {
		
		StringBuilder builder = new StringBuilder();
		
		for(int i = 0 ; i < this.ttsList.size(); i++) {
			File ttsFile = this.ttsList.get(i);
			if(ttsFile.exists()) {
				ttsFile.delete();
				builder.append(this.ttsList.get(i).getName() + " ");
			}
		}
		IVRLog.log(this, getClass(), "DELETE TTS FILES : " + builder.toString());
	}
	
	public void insertTTS(File file) {
		if(ttsList.size() >= MAX_TTS_FILES_LIST) {
			File oldFile = ttsList.remove(0);
			if(oldFile.exists()) {
				IVRLog.log(this, getClass(), "ttsList 사이즈가 Max(" + MAX_TTS_FILES_LIST + ") 를 초과하여 TTS 파일을 순차적으로 삭제합니다.");
				oldFile.delete();
			}
		}
		ttsList.add(file);
	}
	
	public HeaderDto getHeader() {
		return header;
	}
	
	public IVRSession(HeaderDto header) {
		this.header = header;
		lastAccessTime = new Date().getTime();
	}
	
	public void setIVRConfig(Document ivrConfig) {
		dataMap.put("__ivr_config__", ivrConfig);
	}
	
	public Document getIVRConfig() {
		return (Document) dataMap.get("__ivr_config__");
	}
	
	public void setTTSConfig(TTSConfig ttsConfig) {
		dataMap.put("__tts_config__", ttsConfig);
	}
	
	public int getServiceSeq() {
		
		Integer seq = (Integer) dataMap.get("__svcSeq__");
		
		if(seq == null) {
			dataMap.put("__svcSeq__", 1);
		}
		
		int currSeq = seq;
		seq++;
		
		dataMap.put("__svcSeq__", seq);
		return currSeq;
	}
	
	public TTSConfig getTTSConfig() {
		return (TTSConfig) dataMap.get("__tts_config__");
	}
	
	public void setLogContext(LogContext logContext) {
		dataMap.put("__log_context__", logContext);
	}
	
	public LogContext getLogContext() {
		return (LogContext) dataMap.get("__log_context__");
	}
	
	public void setData(String key, Object value) {
		dataMap.put(key, value);
	}
	
	public Object getData(String key) {
		return dataMap.get(key);
	}
	
	public void updateLastAccessTime() {
		lastAccessTime = new Date().getTime();
	}
	
	public long getLastAccessTime() {
		return lastAccessTime;
	}
	
	public void updateServiceCode(HeaderDto headerdto) {
		header.setServiceCode((headerdto.getServiceCode() == null)?"":headerdto.getServiceCode());
	}
	
	@Override
	public String toString() {
		return "[SESSION] " + header + ":" + dataMap;
	}

	public String getMakeSessionTime() {
		return makeSessionTime;
	}

	public void setMakeSessionTime() {
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
		String now = dateFormat.format(new Date());
		this.makeSessionTime =now;
	}
	
	public void updateAni(String ani) {
		header.setAni(ani);
	}
	public void updateDnis(String dnis) {
		header.setDnis(dnis);
	}
}
