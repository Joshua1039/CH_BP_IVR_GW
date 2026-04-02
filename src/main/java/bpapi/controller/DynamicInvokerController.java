package bpapi.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bpapi.bpservice.DynamicInvokerService;
import bpapi.dto.DynamicDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;

@RestController
@RequestMapping("/dynamic")
public class DynamicInvokerController {

	private final DynamicInvokerService dynamicInvokerService;

    public DynamicInvokerController(DynamicInvokerService dynamicInvokerservice) {
        this.dynamicInvokerService = dynamicInvokerservice;
    }
    
    @PostMapping("")
    public DynamicDto dynamicInvoker(@RequestBody DynamicDto requestData) {

    	IVRSession session = IVRSessionManager.getSession(requestData.getHeader());

    	DynamicDto responseData = requestData;
    	
		try {
			if (BPutil.headerCheck(requestData.getHeader())) {
				if (checkParam(requestData)) {
					// 성공
					responseData = dynamicInvokerService.invokeMethod(requestData);		// service 실행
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
			
		}
		return responseData;
	}
    
    
    // DynamicDto checkParam
    private boolean checkParam (DynamicDto dynamicdto) {
    	
    	boolean result = true;
    	try {
//        	if(dynamicdto.getClassName() == null || "".equals(dynamicdto.getClassName())) {
//    			LogService.info(log, dynamicdto.getHeader(), "className이 없습니다.");
//        		result = false;
//        	}
        	if(dynamicdto.getMethodName() == null || "".equals(dynamicdto.getMethodName())) {
    			IVRLog.log(IVRSessionManager.getSession(dynamicdto.getHeader()), getClass(), "methodName이 없습니다.");
        		result = false;
        	}
    	}catch(Exception e) {
    		IVRLog.error(IVRSessionManager.getSession(dynamicdto.getHeader()), getClass(), e.toString(), e);
			result = false;
    	}

        return result;
    }
}
