package bpapi.bpservice;

import java.io.File;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;

import java.util.Calendar;
import java.util.Date;

import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import bpapi.common.XMLDataStore;
import bpapi.dto.XMLNoticeDto;
import bpapi.dto.XMLPropertiesDto;
import bpapi.dto.XMLSeasonDto;
import bpapi.dto.XMLWorktimeDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;

@Service
public class GetXMLDataService {
    
    private static final String XML_CONFIG_FILE_PATH = BPutil.getRootDirectory() + "/conf/"; // XML 파일이 저장된 경로 (conf 파일 경로)

    
	public XMLWorktimeDto worktimeCheck(XMLWorktimeDto worktimedto) {
		
		IVRSession session = IVRSessionManager.getSession(worktimedto.getHeader());

        try {
        	Date today = new Date();

        	String holidaycheck = getHOLIDAYS(session, worktimedto.getdnis(), today);
        	worktimedto.setWorktime("E");

        	if("".equals(holidaycheck)) {
        		// 휴일 X -> 기본 근무시간 체크 (WORKTIME.xml)
            	worktimedto.setHoliday("");
            	String checkworktime = getWORKTIME(session, worktimedto.getdnis(), today);
            	if("E".equals(checkworktime)) {
            		// 근무 X
            		worktimedto.getHeader().setResultMessage("WORKHOLI 파일에 해당 dnis가 없습니다. : " + worktimedto.getdnis());
            		worktimedto.getHeader().setResultCode(errorCode.FILE_NOT_FOUND.getCode());
            		worktimedto.setWorktime("");
            	}else {
            		
            		if("Y".equals(checkworktime)) {
            			worktimedto.setHeader(BPutil.headerSet(worktimedto.getHeader(), errorCode.SUCCESS));
                		worktimedto.setWorktime(checkworktime);
            		}else {
            			// 특별 운영 시간 설정 확인
                    	
            			String checkworkholi = getSWORKTIME(session, worktimedto.getdnis(), today);
                    	if(checkworkholi.equals("Y")) { // 특별 운영시간일 경우 업무시간 Y로
                    		IVRLog.log(session, GetXMLDataService.class, "특별 운영 근무 시간 Y :");
                    		 worktimedto.setWorktime(checkworkholi);
                    	}else {
                    		worktimedto.setWorktime(checkworktime); // 특별 운영시간일 경우 업무시간이 N이면 기존 checkworktime 그대로 실행
                    	}
            		}
        	
            	}
        	}else {
        		// 휴일 O -> 특별 근무시간 체크 (SWORKTIME.xml)
        		// 아래 로직은 일단 보류 (특별 근무시간 체크)
        		worktimedto.setHoliday(holidaycheck);
        		
    			worktimedto.setHeader(BPutil.headerSet(worktimedto.getHeader(), errorCode.SUCCESS));
        		worktimedto.setWorktime("N");
  
            	String checkworkholi = getSWORKTIME(session, worktimedto.getdnis(), today);
            	
            	if(!checkworkholi.equals("Y")) { // 특별 운영 시간도 아닐 경우 마지막 공휴일 시간을 확인 8번 시간 테이블 
            		 checkworkholi = getWORKTIME_SP(session, worktimedto.getdnis(), today, 8);
            		 IVRLog.log(session, GetXMLDataService.class, "공휴일 workTime 8번  근무 시간입니다.: "+checkworkholi);
            	}
            	
            	if("E".equals(checkworkholi)) {
            		// dnis 에러
            		worktimedto.getHeader().setResultMessage("WORKHOLI 파일에 해당 dnis가 없습니다. : " + worktimedto.getdnis());
            		worktimedto.getHeader().setResultCode(errorCode.FILE_NOT_FOUND.getCode());
            		worktimedto.setWorktime("");
            	}else {
            		 IVRLog.log(session, GetXMLDataService.class, "공휴일 휴무 입니다.");
        			worktimedto.setHeader(BPutil.headerSet(worktimedto.getHeader(), errorCode.SUCCESS));
            		worktimedto.setWorktime(checkworkholi);
            	}   		
        	}
        } catch (Exception e) {
        	IVRLog.error(session, GetXMLDataService.class,e.toString(), e);
        	worktimedto.setWorktime("");
        	worktimedto.setHoliday("");
        	worktimedto.setHeader(BPutil.headerSet(worktimedto.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
        }
        return worktimedto;

    }
	
	
	
	
	// NOTICE.xml
	public XMLNoticeDto noticeCheck(XMLNoticeDto noticedto) {
		
		IVRSession session = IVRSessionManager.getSession(noticedto.getHeader());
        try {
        	noticedto = getNOTICE(session, noticedto);
        } catch (Exception e) {
        	IVRLog.error(IVRSessionManager.getSession(noticedto.getHeader()), getClass(), e.toString(), e);
			noticedto.setNoticeAction("");
   			noticedto.setContents("");
   			noticedto.setHeader(BPutil.headerSet(noticedto.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
        }
        return noticedto;
    }
	
	
	// NOTICE.xml
	public XMLNoticeDto noticeCheck_test(XMLNoticeDto noticedto) {
		
		IVRSession session = IVRSessionManager.getSession(noticedto.getHeader());
        try {
        	noticedto = getNOTICE(session, noticedto);
        } catch (Exception e) {
        	IVRLog.error(IVRSessionManager.getSession(noticedto.getHeader()), getClass(), e.toString(), e);
			noticedto.setNoticeAction("");
   			noticedto.setContents("");
   			noticedto.setHeader(BPutil.headerSet(noticedto.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
        }
        return noticedto;
    }
	
	
	// PROPERTIES.xml
	public XMLPropertiesDto propertiesCheck(XMLPropertiesDto propertiesDto) {

		IVRSession session = IVRSessionManager.getSession(propertiesDto.getHeader());
        try {
        	propertiesDto = getPROPERTIES(session, propertiesDto);
        } catch (Exception e) {
        	IVRLog.error(IVRSessionManager.getSession(propertiesDto.getHeader()), getClass(), e.toString(), e);
        	propertiesDto.setType("메인시나리오");
        	propertiesDto.setHeader(BPutil.headerSet(propertiesDto.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
        }
        return propertiesDto;
    }
	
	
	// SEASON.xml
	public XMLSeasonDto seasonCheck(XMLSeasonDto seasondto) {
		
		IVRSession session = IVRSessionManager.getSession(seasondto.getHeader());
        try {
        	seasondto = getSEASON(session, seasondto);
        } catch (Exception e) {
        	IVRLog.error(IVRSessionManager.getSession(seasondto.getHeader()), getClass(), e.toString(), e);
        	seasondto.setType("ETC");
        	seasondto.setHeader(BPutil.headerSet(seasondto.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
        }
        return seasondto;
    }
	
	
    
	// 휴일 체크
	public String getHOLIDAYS(IVRSession session, String dnis, Date today) throws Exception {
		
		String xmlName = "HOLIDAYS";

		
    	SimpleDateFormat formatter_yyyyMMdd = new SimpleDateFormat("yyyyMMdd");
    	String yyyyMMdd = formatter_yyyyMMdd.format(today);
		
    	String MMdd = yyyyMMdd.substring(4, 8);
    	
    	// APIDataStore 메모리 검색
		Document xmlData = XMLDataStore.getData(xmlName);
        
        String expression1 = "/IVR_HOLIDAYS/HOLIDAYS[@DNIS='" + dnis + "']/HOLIDAY[@DATE='" + yyyyMMdd + "']/@HOLIGUBUN";
        String expression2 = "/IVR_HOLIDAYS/HOLIDAYS[@DNIS='" + dnis + "']/HOLIDAY[@DATE='" + MMdd + "']/@HOLIGUBUN";

        String result1 = null;
        String result2 = null;
		if (xmlData == null) {
            // XPath 표현식 설정
			File xmlFile = new File(XML_CONFIG_FILE_PATH, xmlName + ".xml");
			BPutil.openXML(xmlFile, xmlName);
            xmlData = XMLDataStore.getData(xmlName);
            if (xmlData == null) {
//            	return FunctionResult.failure(errorCode.FILE_NOT_FOUND);
            }
    	}
		result1 = BPutil.readXML(xmlData, expression1);
		result2 = BPutil.readXML(xmlData, expression2);

		if("".equals(result1)) {
			return result2;
		}else {
			return result1;
		}
    }
	

	// 특별근무시간 신영증권에서 사용 안할 수 있음
	public String getSWORKTIME(IVRSession session, String dnis, Date today) throws Exception{
		
		String xmlName = "SWORKTIME";

    	SimpleDateFormat formatter_yyyyMMdd = new SimpleDateFormat("yyyyMMdd");
    	String yyyyMMdd = formatter_yyyyMMdd.format(today);
    	
		
		try {
	    	// APIDataStore 메모리 검색
			Document xmlData = XMLDataStore.getData(xmlName);
	        String expression = String.format("/IVR_SWORKTIME/SWORKTIME[@DNIS='%s']", dnis);

			if (xmlData == null) {
	            // XPath 표현식 설정
				File xmlFile = new File(XML_CONFIG_FILE_PATH, xmlName + ".xml");
				BPutil.openXML( xmlFile, xmlName);
	            xmlData = XMLDataStore.getData(xmlName);
	            if (xmlData == null) {
	            	return "E";
//	            	return FunctionResult.failure(errorCode.FILE_NOT_FOUND);
	            }
	    	}
			
			NodeList result = null;
			result = BPutil.readXMLAsNodeList(xmlData, expression);
	        
	        if (result != null) {
	        	
	        	SimpleDateFormat formatter_HHmm = new SimpleDateFormat("HHmm");
	        	String HHmm = formatter_HHmm.format(today);
	    		int nowTime = Integer.parseInt(HHmm);
	        	
                Element noticeElement = (Element) result.item(0);
                
                String SPECIAL_DT		= noticeElement.getAttribute("SPECIAL_DT");		
                
                
                if (SPECIAL_DT.equals(yyyyMMdd)) {
                	IVRLog.log(session, GetXMLDataService.class, "Special 근무 날짜 같음 Y :"+SPECIAL_DT+" == "+yyyyMMdd);
                } else {
                    IVRLog.log(session, GetXMLDataService.class, "Special 근무 날짜가 다름 N");
                    return "N";
                }

                String STARTTIME	= noticeElement.getAttribute("STARTTIME");		// 근무시작시간
                String ENDTIME		= noticeElement.getAttribute("ENDTIME");		// 근무종료시간
                String L_STARTTIME	= noticeElement.getAttribute("L_STARTTIME");	// 점심시작시간
                String L_ENDTIME	= noticeElement.getAttribute("L_ENDTIME");		// 점심종료시간

  
                
        		int startTime = Integer.parseInt(STARTTIME);
        		int endTime = Integer.parseInt(ENDTIME);

        		int L_startTime = Integer.parseInt((L_STARTTIME));
        		int L_endTime = Integer.parseInt((L_ENDTIME));
        		
        		
        		
        		
        		if(startTime <= nowTime && nowTime < endTime) {
        			if(L_startTime <= nowTime && nowTime <= L_endTime){
        				return "L";
        			}else {
        				IVRLog.log(session, GetXMLDataService.class, "Special 근무 시간 (Y) :");
        				return "Y";
        			}
        		}else {
        			IVRLog.log(session, GetXMLDataService.class, "Special 근무 시간 외 (N) :");
        			return "N";
        		}
	        }else {
	        	// DNIS 에 특별 근무시간 세팅이 안된 경우 -> 근무 X
	        	return "N";
	        }
		}catch(Exception e) {
			  IVRLog.log(session, GetXMLDataService.class, "Special 근무시간 catch로 빠짐 ");
			return "E";
		}
    }
	
	
	
	public String getWORKTIME(IVRSession session, String dnis, Date today) throws Exception {
		
    	Calendar cal = Calendar.getInstance();
    	cal.setTime(today);
    	
    	int DAY_OF_WEEK = cal.get(Calendar.DAY_OF_WEEK);	// 1:일 ~ 7:토
		
    	SimpleDateFormat formatter_HHmm = new SimpleDateFormat("HHmm");
    	String HHmm = formatter_HHmm.format(today);
		
		String xmlName = "WORKTIME";
    	
    	// APIDataStore 메모리 검색
		Document xmlData = XMLDataStore.getData(xmlName);
        String expression = String.format("/IVR_WORKTIMES/WORKTIMES[@DNIS='" + dnis + "']/WORKTIME[@DATETYPE='" + DAY_OF_WEEK + "']/@TIME");	// 규격 세팅
        
        String result = null;
		if (xmlData == null) {
            // XPath 표현식 설정
			File xmlFile = new File(XML_CONFIG_FILE_PATH, xmlName + ".xml");
			BPutil.openXML(xmlFile, xmlName);
            xmlData = XMLDataStore.getData(xmlName);
            if (xmlData == null) {
            	return "E";
            }
    	}
		result = BPutil.readXML(xmlData, expression); // 0900:1800|1200:1300

		if("".equals(result)) {
			// 근무 요일 아님
			return "N";
		}

		String workTimeList = result.split("\\|")[0];
		String lunchTimeList = result.split("\\|")[1];
		
		int startTime = Integer.parseInt(workTimeList.split(":")[0]);
		int endTime = Integer.parseInt(workTimeList.split(":")[1]);
		int nowTime = Integer.parseInt(HHmm);
				
		 IVRLog.log(session, GetXMLDataService.class, "업무시간 확인 :"+workTimeList.split(":")[0]+" => "+HHmm+" < "+workTimeList.split(":")[1]);
		 
		if(startTime <= nowTime && nowTime < endTime) {
			
			int lunchStartTime = Integer.parseInt(lunchTimeList.split(":")[0]);
			int lunchEndTime = Integer.parseInt(lunchTimeList.split(":")[1]);

			if(lunchStartTime <= nowTime && nowTime <= lunchEndTime) {
				return "L";
			}else {
				return "Y";
			}
		}else {
			return "N";
		}
    }
		
	
public String getWORKTIME_SP(IVRSession session, String dnis, Date today,int DAY_OF_WEEK) throws Exception {
		
    	Calendar cal = Calendar.getInstance();
    	cal.setTime(today);
    	
		
    	SimpleDateFormat formatter_HHmm = new SimpleDateFormat("HHmm");
    	String HHmm = formatter_HHmm.format(today);
		
		String xmlName = "WORKTIME";
    	
    	// APIDataStore 메모리 검색
		Document xmlData = XMLDataStore.getData(xmlName);
        String expression = String.format("/IVR_WORKTIMES/WORKTIMES[@DNIS='" + dnis + "']/WORKTIME[@DATETYPE='" + DAY_OF_WEEK + "']/@TIME");	// 규격 세팅
        
        String result = null;
		if (xmlData == null) {
            // XPath 표현식 설정
			File xmlFile = new File(XML_CONFIG_FILE_PATH, xmlName + ".xml");
			BPutil.openXML( xmlFile, xmlName);
            xmlData = XMLDataStore.getData(xmlName);
            if (xmlData == null) {
//            	return FunctionResult.failure(errorCode.FILE_NOT_FOUND);
            }
    	}
		result = BPutil.readXML(xmlData, expression); // 0900:1800|1200:1300

		if("".equals(result)) {
			// 근무 요일 아님
			return "N";
		}

		String workTimeList = result.split("\\|")[0];
		String lunchTimeList = result.split("\\|")[1];
		
		int startTime = Integer.parseInt(workTimeList.split(":")[0]);
		int endTime = Integer.parseInt(workTimeList.split(":")[1]);
		int nowTime = Integer.parseInt(HHmm);
				
		if(startTime <= nowTime && nowTime < endTime) {
			
			int lunchStartTime = Integer.parseInt(lunchTimeList.split(":")[0]);
			int lunchEndTime = Integer.parseInt(lunchTimeList.split(":")[1]);

			if(lunchStartTime <= nowTime && nowTime <= lunchEndTime) {
				return "L";
			}else {
				return "Y";
			}
		}else {
			return "N";
		}
    }
	
	public XMLNoticeDto getNOTICE(IVRSession session, XMLNoticeDto noticedto) throws Exception {
		
		String xmlName = "NOTICE";

		
    	Date today = new Date();
    	Calendar cal = Calendar.getInstance();
    	cal.setTime(today);
    	
    	SimpleDateFormat formatter_yyyyMMddHHmm = new SimpleDateFormat("yyyyMMddHHmm");
    	String yyyyMMddHHmm = formatter_yyyyMMddHHmm.format(today);
		
    	
    	// APIDataStore 메모리 검색
		Document xmlData = XMLDataStore.getData(xmlName); 
		
		if (xmlData == null) {
            // XPath 표현식 설정
			File xmlFile = new File(XML_CONFIG_FILE_PATH, xmlName + ".xml");
			BPutil.openXML(xmlFile, xmlName);
            xmlData = XMLDataStore.getData(xmlName);
            if (xmlData == null) {
    			throw new FileNotFoundException(xmlFile.getAbsolutePath() + " " + xmlName + ".xml");
            }
    	}

        String expression = String.format("/IVR_NOTICE/NOTICE[@DNIS='%s']", noticedto.getDnis());
        
        NodeList result = BPutil.readXMLAsNodeList(xmlData, expression);
        
        if (result != null) {
            for (int i = 0; i < result.getLength(); i++) {
                Element noticeElement = (Element) result.item(i);
                String VIEW_FL		= noticeElement.getAttribute("VIEW_FL");				// 사용여부

                if("Y".equals(VIEW_FL)) {
                    long now		= Long.parseLong(yyyyMMddHHmm);
                    long startTime	= Long.parseLong(noticeElement.getAttribute("START_TIME"));
                    long endTime	= Long.parseLong(noticeElement.getAttribute("END_TIME"));
                    if(startTime <= now && now <= endTime) {
                    	String contents = noticeElement.getAttribute("CONTENTS");			// 내용
                    	String noticeAction = noticeElement.getAttribute("NOTICEACTION");	// IVR 종료여부(전화종료: Y, 계속전화: N)

                    	noticedto.setContents(contents);
                    	noticedto.setNoticeAction(noticeAction);
                    	noticedto.setPlayYN("Y");
                    	break;
                    }
                }
            }
        }
        return noticedto;
    }
	
	
	
	
	public XMLSeasonDto getSEASON(IVRSession session, XMLSeasonDto seasondto) throws Exception {
		
		String xmlName = "SEASON";
		
    	Date today = new Date();
    	Calendar cal = Calendar.getInstance();
    	cal.setTime(today);
    	
    	SimpleDateFormat formatter_yyyyMMdd = new SimpleDateFormat("yyyyMMdd");
    	String yyyyMMdd = formatter_yyyyMMdd.format(today);
		int nowDate = Integer.parseInt(yyyyMMdd);
    	
    	// APIDataStore 메모리 검색
		Document xmlData = XMLDataStore.getData(xmlName); 
				
		if (xmlData == null) {
            // XPath 표현식 설정
			File xmlFile = new File(XML_CONFIG_FILE_PATH, xmlName + ".xml");
			BPutil.openXML( xmlFile, xmlName);
            xmlData = XMLDataStore.getData(xmlName);
            if (xmlData == null) {
    			throw new FileNotFoundException(xmlFile.getAbsolutePath() + " " + xmlName + ".xml");
            }
    	}

        String expression = String.format("/IVR_SEASON/SEASON");
        
        NodeList result = BPutil.readXMLAsNodeList( xmlData, expression);

        seasondto.setType("ETC");	// default setting
        
        if (result != null) {
            for (int i = 0; i < result.getLength(); i++) {
                Element noticeElement = (Element) result.item(i);
                String START_DT	= noticeElement.getAttribute("START_DT");	// 사용여부
                String END_DT	= noticeElement.getAttribute("END_DT");		// 사용여부
                String type		= noticeElement.getAttribute("TYPE");		// 사용여부

                int startDate	= Integer.parseInt(START_DT);
                int endDate		= Integer.parseInt(END_DT);
                
                if(startDate <= nowDate && nowDate <= endDate) {
                	seasondto.setType(type);
                	break;
                }
            }
        }
        return seasondto;
    }
	
	
	

	public XMLPropertiesDto getPROPERTIES(IVRSession session, XMLPropertiesDto propertiesDto) throws Exception {
		
		String xmlName = "PROPERTIES";
    	
    	// APIDataStore 메모리 검색
		Document xmlData = XMLDataStore.getData(xmlName); 
				
		if (xmlData == null) {
            // XPath 표현식 설정
			File xmlFile = new File(XML_CONFIG_FILE_PATH, xmlName + ".xml");
			BPutil.openXML( xmlFile, xmlName);
            xmlData = XMLDataStore.getData(xmlName);
            if (xmlData == null) {
    			throw new FileNotFoundException(xmlFile.getAbsolutePath() + " " + xmlName + ".xml");
            }
    	}	
		
    	String key1 = "위기상황";
    	String key2 = "천재지변";
		String cheonjaejibyeonYN = "N";
		String wigisanghwangYN = "N";
		
		String expression1 = String.format("/IVR_PROPERTIES/PROPERTIES[@DNIS='" + propertiesDto.getHeader().getDnis()+ "']/PROPERTY[@KEY='" + key1 + "']/@VALUE");
		String expression2 = String.format("/IVR_PROPERTIES/PROPERTIES[@DNIS='" + propertiesDto.getHeader().getDnis()+ "']/PROPERTY[@KEY='" + key2 + "']/@VALUE");
		
		wigisanghwangYN = BPutil.readXML(xmlData, expression1);
		cheonjaejibyeonYN = BPutil.readXML(xmlData, expression2);
		
		if(wigisanghwangYN.equals("Y")) {
			propertiesDto.setType("위기상황");
		}else if(cheonjaejibyeonYN.equals("Y")) {
			propertiesDto.setType("천재지변");
		}
		
		//System.out.println("propertiesDto.getType() : "+propertiesDto.getType());
		/*
        NodeList result = BPutil.readXMLAsNodeList(session, xmlData, expression);

        propertiesDto.setType("ETC");	// default setting
        
        if (result != null) {
            for (int i = 0; i < result.getLength(); i++) {
                Element noticeElement = (Element) result.item(i);
              
                String KEY	= noticeElement.getAttribute("KEY");		// 천재지면 or 위기상황
                String VALUE	= noticeElement.getAttribute("VALUE");	// N : 사용안함, Y : 사용함
                if("Y".equals(VALUE)) {
                	propertiesDto.setType(KEY);
                	break;
                }
            }
        }
        
        */
        return propertiesDto;
    }
	
	
}