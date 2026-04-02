package bpapi.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonRawValue;

import bpapi.bpservice.GwaveAPIService;
import bpapi.dto.ApiInfoDto;
import bpapi.dto.CustInfoDto;
import bpapi.dto.SocketDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;


@RestController
@RequestMapping("/gwave")
public class GwaveAPIController {

    private final GwaveAPIService siteAPIService;

    public GwaveAPIController(GwaveAPIService siteAPIService) {
        this.siteAPIService = siteAPIService;
    }
	

    /**
     * @param request data : JSON
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 		},
     * 		"requestBody":{
     *     		"rr_id":"20001184438",
     * 		}
     */
    // 후원자 정보조회 : selectsponser
    @PostMapping(value="/selectsponser", produces=MediaType.APPLICATION_JSON_VALUE)
    @JsonRawValue
    public CustInfoDto selectsponser(@RequestBody CustInfoDto requestData) {

		IVRSession session = IVRSessionManager.getSession(requestData.getHeader());
		try {
			siteAPIService.selectSponser(requestData);			
		}catch(Exception e) {
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			requestData.setHeader(BPutil.headerSet(requestData.getHeader(), errorCode.EXCEPTION_ERROR));
		}
		IVRLog.log(session, GwaveAPIService.class, "[selectsponser] 최종 requestData : " + requestData);
		return requestData;	
	}
    
    
    /**
     * @param request data : JSON
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 		},
     * 		"requestBody":{
     *     		"rr_id":"20001184438",
     * 		}
     */
    // 테스트계 테스트용  후원자 정보조회 : selectsponser_test
    @PostMapping(value="/selectsponser_test", produces=MediaType.APPLICATION_JSON_VALUE)
    @JsonRawValue
    public CustInfoDto selectsponser_test(@RequestBody CustInfoDto requestData) {

		IVRSession session = IVRSessionManager.getSession(requestData.getHeader());
		IVRLog.log(session, getClass(), "[테스트계] selectsponser_test START");
		try {
			siteAPIService.selectSponser_test(requestData);			
		}catch(Exception e) {
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			requestData.setHeader(BPutil.headerSet(requestData.getHeader(), errorCode.EXCEPTION_ERROR));
		}
		IVRLog.log(session, GwaveAPIService.class, "[selectsponser] 최종 requestData : " + requestData);
		return requestData;	
	}

    
    //기부금 영수증 발행 운영
    @PostMapping("/receiptdonatesend")
    public ApiInfoDto receiptdonatesend(@RequestBody ApiInfoDto apiInfoDto) {
    	int cnt =1;
		IVRSession session = IVRSessionManager.getSession(apiInfoDto.getHeader());
		try { // 이중등록 후원자
			String custIds 	= apiInfoDto.getEcsReqSpnsorUk();
			apiInfoDto.setTmpResultYN("N");
		//	IVRLog.log(session, GwaveAPIService.class, "#############custIds..:" + apiInfoDto.getEcsReqSpnsorUk());
			if (custIds != null && !custIds.trim().isEmpty()) {
				
				  if (custIds.contains(",")) {
				//		IVRLog.log(session, GwaveAPIService.class, "#############이중등록입니다..:" + apiInfoDto.getEcsReqSpnsorUk());
					    String[] ids = custIds.split(",");
					    for (String id : ids) {
					        String custId = id.trim();
					        if (custId.isEmpty()) continue;
					    	
					        apiInfoDto = siteAPIService.receiptdonatesendList(apiInfoDto,custId);	
					        IVRLog.log(session, GwaveAPIService.class, "이중등록 후원자"+cnt+"번 정보로 API 요청" + custId.substring(0, 5) + "*".repeat(custId.length() - 5));
					        if(apiInfoDto.getResponseCode().equals("200")|| apiInfoDto.getResponseCode().equals("201")) {
					        	IVRLog.log(session, GwaveAPIService.class, "이중등록 후원자"+cnt+"번 api 발송 성공 :" + custId.substring(0, 5) + "*".repeat(custId.length() - 5));
					        	apiInfoDto.setTmpResultYN("Y");
							}
					        cnt++;
					    }
					    
					     if(apiInfoDto.getTmpResultYN().equals("Y")) {
							  IVRLog.log(session, GwaveAPIService.class, "이중등록 후원자 API 발송 최종 성공");
								apiInfoDto.setRet("00");
								apiInfoDto.setResponseCode("201");
						  }else {
							  IVRLog.log(session, GwaveAPIService.class, "이중등록 후원자 API 발송 최종 실패");
								apiInfoDto.setRet("99");
								apiInfoDto.setResponseCode("503");
						  }
					       
				        // 다중 처리 로직
				    } else {
				    	IVRLog.log(session, GwaveAPIService.class, "단일 후원자 API 발송 " + apiInfoDto.getEcsReqSpnsorUk().substring(0, 5) + "*".repeat(apiInfoDto.getEcsReqSpnsorUk().length() - 5));
						siteAPIService.receiptdonatesend(apiInfoDto);		
				    }
				  
				
			}
			
				
		}catch(Exception e) {
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
		}
		IVRLog.log(session, GwaveAPIService.class, "[receiptdonatesend] 최종 requestData : " + apiInfoDto);
		return apiInfoDto;	
	}
    
    
    //기부금 영수증 발행 테스트용 
    @PostMapping("/receiptdonatesend_test")
    public ApiInfoDto receiptdonatesend_test(@RequestBody ApiInfoDto apiInfoDto) {
    	int cnt =1;
		IVRSession session = IVRSessionManager.getSession(apiInfoDto.getHeader());
		IVRLog.log(session, getClass(), "[테스트계] receiptdonatesend_test START");
		try { // 이중등록 후원자
			String custIds 	= apiInfoDto.getEcsReqSpnsorUk();
			apiInfoDto.setTmpResultYN("N");
		//	IVRLog.log(session, GwaveAPIService.class, "#############custIds..:" + apiInfoDto.getEcsReqSpnsorUk());
			if (custIds != null && !custIds.trim().isEmpty()) {
				
				  if (custIds.contains(",")) {
				//		IVRLog.log(session, GwaveAPIService.class, "#############이중등록입니다..:" + apiInfoDto.getEcsReqSpnsorUk());
					    String[] ids = custIds.split(",");
					    for (String id : ids) {
					        String custId = id.trim();
					        if (custId.isEmpty()) continue;
					    	
					        apiInfoDto = siteAPIService.receiptdonatesendList_test(apiInfoDto,custId);	
					        IVRLog.log(session, GwaveAPIService.class, "이중등록 후원자"+cnt+"번 정보로 API 요청" + custId.substring(0, 5) + "*".repeat(custId.length() - 5));
					        if(apiInfoDto.getResponseCode().equals("200")|| apiInfoDto.getResponseCode().equals("201")) {
					        	IVRLog.log(session, GwaveAPIService.class, "이중등록 후원자"+cnt+"번 api 발송 성공 :" + custId.substring(0, 5) + "*".repeat(custId.length() - 5));
					        	apiInfoDto.setTmpResultYN("Y");
							}
					        cnt++;
					    }
					    
					     if(apiInfoDto.getTmpResultYN().equals("Y")) {
							  IVRLog.log(session, GwaveAPIService.class, "이중등록 후원자 API 발송 최종 성공");
								apiInfoDto.setRet("00");
								apiInfoDto.setResponseCode("201");
						  }else {
							  IVRLog.log(session, GwaveAPIService.class, "이중등록 후원자 API 발송 최종 실패");
								apiInfoDto.setRet("99");
								apiInfoDto.setResponseCode("503");
						  }
					       
				        // 다중 처리 로직
				    } else {
				    	IVRLog.log(session, GwaveAPIService.class, "단일 후원자 API 발송 " + apiInfoDto.getEcsReqSpnsorUk().substring(0, 5) + "*".repeat(apiInfoDto.getEcsReqSpnsorUk().length() - 5));
						siteAPIService.receiptdonatesend_test(apiInfoDto);		
				    }
				  
				
			}
			
				
		}catch(Exception e) {
			IVRLog.error(session, GwaveAPIService.class, e.toString(), e);
			apiInfoDto.setHeader(BPutil.headerSet(apiInfoDto.getHeader(), errorCode.EXCEPTION_ERROR));
		}
		IVRLog.log(session, GwaveAPIService.class, "[receiptdonatesend] 최종 requestData : " + apiInfoDto);
		return apiInfoDto;	
	}
}
