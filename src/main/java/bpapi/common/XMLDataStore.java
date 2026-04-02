package bpapi.common;

import java.util.Map;

import java.util.concurrent.ConcurrentHashMap;
import org.w3c.dom.Document;
import bpapi.log.IVRLog;

/**
 * 모든 xmlData을 담고 있는 저장소
 * XMLDataStore.getData(fileName) : 해당 XMLData 객체 나옴
 * XMLDataStore.upDate(XMLData)   : 해당 객체 메모링 업데이트
 */
 
public class XMLDataStore {
	
	private static XMLDataStore _instance;
	
	// xmlName을 키로 하는 XMLData 저장소
    private Map<String, Document> xmlDataMap = new ConcurrentHashMap<>();

    private XMLDataStore() {}
    
    // 특정 xmlName에 해당하는 데이터 조회
    public static Document getData(String xmlName) {
    	
    	if(_instance == null) {
    		_instance = new XMLDataStore();
    	}
    	
    	return _instance.xmlDataMap.get(xmlName);
    }

    // 데이터 추가 또는 업데이트
    public static void updateData(String xmlName, Document xmlData) {

    	if(_instance == null) {
    		_instance = new XMLDataStore();
    	}
    	
        if (xmlName == null || "".equals(xmlName)) {
            IVRLog.log(XMLDataStore.class, "경고 : xmlName이 null 또는 빈값입니다. 기본값을 유지합니다.");
            return;
        }
    	
        if (xmlData == null) {
        	IVRLog.log(XMLDataStore.class, "경고 : null 데이터로 메모리를 업데이트하려고 합니다. 기본값을 유지합니다.");
            return;
        }
        _instance.xmlDataMap.put(xmlName, xmlData); // 기존 값 덮어쓰기 (없으면 추가)
        
        if("MENTLIST".equals(xmlName)) {			// 2025-08-14 추가
        	MentListStore.updateData(xmlData);
        }
        
        IVRLog.log(XMLDataStore.class, "XMLData Memory Update : " + xmlName);
    }

    // 모든 데이터 조회
    public static Map<String, Document> getAllData() {
    	
    	if(_instance == null) {
    		_instance = new XMLDataStore();
    	}
    	
        return new ConcurrentHashMap<>(_instance.xmlDataMap); // 불변 맵 반환
    }
	
}
