package bpapi.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import bpapi.log.IVRLog;

public class MentListStore {
	private static MentListStore _instance = new MentListStore();
	
	// mentName을 키로 하는 멘트 리스트 저장소
    private volatile Map<String, String> mentDataMap = new ConcurrentHashMap<>();

    private MentListStore() {}
    
    // 특정 mentName에 해당하는 멘트 조회
    public static String getData(String mentName) {
    	
    	if(_instance == null) {
    		_instance = new MentListStore();
    	}
    	
    	return _instance.mentDataMap.get(mentName);
    }

    // MENTLIST.xml 변경 시 해당 함수를 호출하여 데이터 업데이트
    public static void updateData(Document mentListXML) {

    	if(_instance == null) {
    		_instance = new MentListStore();
    	}
    	
        if (mentListXML == null) {
        	IVRLog.log(XMLDataStore.class, "경고 : MENTLIST.xml 이 null입니다. 기본값을 유지합니다.");
            return;
        }
        
    	Map<String, String> mentMap = new ConcurrentHashMap<>();
    	
    	
    	mentListXML.getDocumentElement().normalize();
    	
		NodeList mentList = mentListXML.getElementsByTagName("MENT");
		
		for(int i = 0 ; i < mentList.getLength();i++) {
			
			Node node = mentList.item(i);
			
			if(node.getNodeType() == Node.ELEMENT_NODE) {
				Element element = (Element) node;
				String mentName = element.getAttribute("CODE");
				String message = element.getTextContent().trim();
				mentMap.put(mentName, message);
			}
		}

//		_instance.mentDataMap.clear();
//		_instance.mentDataMap.putAll(mentMap);
		_instance.mentDataMap = mentMap;		// volatile : 항상 최신 참조를 보게 함, _instance.mentDataMap 객체가 null 인 경우를 없앰
		
        IVRLog.log(XMLDataStore.class, "MentListStore Memory Update");
    }

    // 모든 데이터 조회
    public static Map<String, String> getAllData() {
    	
    	if(_instance == null) {
    		_instance = new MentListStore();
    	}
    	
        return new ConcurrentHashMap<>(_instance.mentDataMap); // 불변 맵 반환
    }
	
    
    // 맵 사이즈 체크
    public static int getMapLength() {
    	
    	if(_instance == null) {
    		_instance = new MentListStore();
    	}
    	
    	return _instance.mentDataMap.size();
    }    
}
