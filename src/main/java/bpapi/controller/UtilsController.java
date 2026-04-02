package bpapi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bpapi.log.IVRLog;
import bpapi.session.IVRSessionManager;


@RestController
@RequestMapping("/util")
public class UtilsController {
	
    @GetMapping("/ping")
    public String pingCheck() {
    	return "pong";
    }
    
    // GET 요청으로 현재 세션 개수 체크
    @GetMapping("/sessionCount")
    public String sessionCountCheck() {
    	
    	int sessionCount = IVRSessionManager.getSessionCount();
    	return String.valueOf(sessionCount);
    }
}
