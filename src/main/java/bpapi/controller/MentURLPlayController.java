package bpapi.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bpapi.bpservice.MentURLPlayService;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;


@RestController
@RequestMapping("/wav")
public class MentURLPlayController {
	
    private final MentURLPlayService mentURLPlayService;

    public MentURLPlayController(MentURLPlayService mentURLPlayService) {
        this.mentURLPlayService = mentURLPlayService;
    }
    
    @GetMapping("/**")
    public ResponseEntity<Resource> getWavFile(
    		@RequestParam(required = false) String ani,
    		@RequestParam(required = false) String ucid,
    		@RequestParam(required = false) String dnis,
    		@RequestParam(required = false) String ment,
    		HttpServletRequest request
    		){
    	
		ani		= (ani == null)	?"":ani;
		ucid	= (ucid == null)?"":ucid;
		dnis	= (dnis == null)?"":dnis;
		ment	= (ment == null)?"":ment;
		
    	try {
    		if(!"".equals(ucid)) {
    			IVRSession session = IVRSessionManager.getSession(ucid);
    			if(session == null) {
    				if(checkIP(request.getRemoteAddr())) {
                		IVRLog.error(getClass(), "세션이 존재하지 않습니다. 비정상 접근입니다. IP : [" + request.getRemoteAddr() + "]");
                		IVRLog.error(getClass(), "세션이 존재하지 않습니다. 비정상 접근입니다. ani : [" + ani + "], dnis : [" + dnis + "], ucid : [" + ucid + "], ment : [" + ment + "]");
    				}else {
                		IVRLog.log(getClass(), "웹 URL 접근 IP : [" + request.getRemoteAddr() + "], ment : [" + ment + "]");
    				}
    				return mentURLPlayService.playWavFile(ment);
    			}else {
    				session.updateLastAccessTime();		// 멘트 플레이 시 마지막 세션 접근 시간 업데이트 [특이 케이스] 막 쓰면 안됨
    				return mentURLPlayService.playWavFile(session, ment);
    			}
    		}else {
				if(checkIP(request.getRemoteAddr())) {
	           		IVRLog.error(getClass(), "ucid가 존재하지 않습니다. 비정상 접근입니다. IP : [" + request.getRemoteAddr() + "]");
	        		IVRLog.error(getClass(), "ucid가 존재하지 않습니다. 비정상 접근입니다. ani : [" + ani + "], dnis : [" + dnis + "], ucid : [" + ucid + "], ment : [" + ment + "]");
				}else {
            		IVRLog.log(getClass(), "웹 URL 접근 IP : [" + request.getRemoteAddr() + "], ment : [" + ment + "]");
				}
    			return mentURLPlayService.playWavFile(ment);
    		}
       	}catch(Exception e) {
    		IVRLog.error(getClass(), e.toString(), e);
    		return ResponseEntity.notFound().build();
    	}
    }
    
    public boolean checkIP(String ip) {
    	
    	if (ip.startsWith("192.168.217.23") || ip.startsWith("192.168.217.43")) {
        	return true;    		
    	}else {
    		return false;
    	}
    }    
}
