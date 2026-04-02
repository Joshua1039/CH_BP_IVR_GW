package bpapi.controller;

import org.springframework.web.bind.annotation.PostMapping;



import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bpapi.bpservice.GetXMLDataService;
import bpapi.dto.XMLNoticeDto;
import bpapi.dto.XMLPropertiesDto;
import bpapi.dto.XMLSeasonDto;
import bpapi.dto.XMLWorktimeDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;


 
@RestController
@RequestMapping("/getxmldata")
public class GetXMLDataController {

    private final GetXMLDataService getXMLDataService;

    public GetXMLDataController(GetXMLDataService getXMLDataService) {
        this.getXMLDataService = getXMLDataService;
    }
    
    /**
     * @param request data : JSON
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 		},
     *     "dnis":"9600",
     * }
     */
    @PostMapping("/worktime")
    public XMLWorktimeDto worktime(@RequestBody XMLWorktimeDto requestData) {

    	IVRSession	session	= IVRSessionManager.getSession(requestData.getHeader());
    	
    	XMLWorktimeDto responseData = requestData;
    	
		try {
			if (BPutil.headerCheck(requestData.getHeader())) {
				if (checkParam(requestData)) {
					// 성공
					responseData = getXMLDataService.worktimeCheck(requestData);		// service 실행
				}else {
	    			IVRLog.log(session, getClass(), "파라미터 값이 들어있지 않습니다.");
	    			responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.INPUT_PARAM_NULL));
				}
			}else {
				// header not setting error
				IVRLog.log(session, getClass(), "헤더 값이 들어있지 않습니다.");   
				responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.INPUT_HEADER_NULL));
			}
		}catch(Exception e) {
			IVRLog.error(session, getClass(), e.toString(), e);
			responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
   			responseData.setWorktime("");
		}
		return responseData;
	}

    
    /**
     * @param request data : JSON
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 		},
     *     "dnis":"9600"
     * }
     */
    @PostMapping("/notice")
    public XMLNoticeDto notice(@RequestBody XMLNoticeDto requestData) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(requestData.getHeader());
		requestData.setPlayYN("N");
    	XMLNoticeDto responseData = requestData;
    	
		try {
			if (BPutil.headerCheck(requestData.getHeader())) {
				if (checkParam(requestData)) {
					// 성공

					responseData = getXMLDataService.noticeCheck(requestData);		// service 실행
				}else {
	    			IVRLog.log(session, getClass(), "파라미터 값이 들어있지 않습니다.");
	    			responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.INPUT_PARAM_NULL));
				}
			}else {
				// header not setting error
				IVRLog.log(session, getClass(), "헤더 값이 들어있지 않습니다.");   
				responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.INPUT_HEADER_NULL));
			}
		}catch(Exception e) {
			IVRLog.error(session, getClass(), "", e);
			responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
   			responseData.setNoticeAction("");
   			responseData.setContents("");
		}
		return responseData;
	}
    
    
    /**
     * @param request data : JSON
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 		}
     * }
     */
    @PostMapping("/properties")
    public XMLPropertiesDto properties(@RequestBody XMLPropertiesDto requestData) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(requestData.getHeader());
    	requestData.setType("메인시나리오");
    	XMLPropertiesDto responseData = requestData;
    	
		try {
			if (BPutil.headerCheck(requestData.getHeader())) {
				responseData = getXMLDataService.propertiesCheck(requestData);		// service 실행
			}else {
				// header not setting error
				IVRLog.log(session, getClass(), "헤더 값이 들어있지 않습니다.");   
				responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.INPUT_HEADER_NULL));
			}
		}catch(Exception e) {
			IVRLog.error(session, getClass(), "", e);
			responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
	    	requestData.setType("메인시나리오");
		}
		return responseData;
	}
    
    
    
    /**
     * @param request data : JSON
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 		}
     * }
     */
    @PostMapping("/season")
    public XMLSeasonDto notice(@RequestBody XMLSeasonDto requestData) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(requestData.getHeader());
    	requestData.setType("ETC");
		XMLSeasonDto responseData = requestData;
    	
		try {
			if (BPutil.headerCheck(requestData.getHeader())) {
				responseData = getXMLDataService.seasonCheck(requestData);		// service 실행
			}else {
				// header not setting error
				IVRLog.log(session, getClass(), "헤더 값이 들어있지 않습니다.");   
				responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.INPUT_HEADER_NULL));
			}
		}catch(Exception e) {
			IVRLog.error(session, getClass(), "", e);
			responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
	    	requestData.setType("ETC");
		}
		return responseData;
	}
    
    
    // worktimeDto checkParam
    private boolean checkParam (XMLWorktimeDto worktimedto) {
    	
    	boolean result = true;
    	try {
        	if(worktimedto.getdnis() == null || "".equals(worktimedto.getdnis())) {
        		result = false;
        	}
    	}catch(Exception e) {
    		IVRLog.error(IVRSessionManager.getSession(worktimedto.getHeader()), getClass(), e.toString(), e);
			result = false;
    	}
        return result;
    }
    
    // noticeDto checkParam
    private boolean checkParam (XMLNoticeDto noticedto) {
    	
    	boolean result = true;
    	try {
        	if(noticedto.getDnis() == null || "".equals(noticedto.getDnis())) {
        		result = false;
        	}
    	}catch(Exception e) {
    		IVRLog.error(IVRSessionManager.getSession(noticedto.getHeader()), getClass(), e.toString(), e);
			result = false;
    	}
        return result;
    }
    
}
