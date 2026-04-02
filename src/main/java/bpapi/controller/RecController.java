package bpapi.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bpapi.bpservice.RecService;
import bpapi.dto.RecDto;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;


@RestController
@RequestMapping("/rec")
public class RecController {
	
	private final RecService recService;
    
	public RecController(RecService recService) {
        this.recService = recService;
    }

	
    @PostMapping("/start")
    public RecDto recAPIStart(@RequestBody RecDto recDto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(recDto.getHeader());
    	
    	try {
			recService.recStart(recDto,"//REC/IP1"); 	    		
	        IVRLog.log(session, getClass(), "recv1 : " + recDto.toJson());
	        recService.recStart(recDto,"//REC/IP2"); 	    		
	        IVRLog.log(session, getClass(), "recv2 : " + recDto.toJson());
    	}catch(Exception e) {
	        IVRLog.error(session, RecController.class, e.toString());	    		
    	}
    	
        return recDto;
    }
    
    @PostMapping("/end")
    public RecDto recAPIEnd(@RequestBody RecDto recDto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(recDto.getHeader());
    	
		recService.sendRecAPIEnd(recDto,"//REC/IP1"); 
        IVRLog.log(session, getClass(), "recv1 : " + recDto.toJson());
    	recService.sendRecAPIEnd(recDto,"//REC/IP2"); 
        IVRLog.log(session, getClass(), "recv2 : " + recDto.toJson());
        
        // getTTSFile 실행하여 결과 반환
        return recDto;
    }
    
    
    
    @PostMapping("/update")
    public RecDto recAPIUpdate(@RequestBody RecDto recDto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(recDto.getHeader());
    	
		recService.sendRecAPIUpdate(recDto, "//REC/IP1"); 
		   IVRLog.log(session, getClass(), "recv1 : " + recDto.toJson());
		recService.sendRecAPIUpdate(recDto, "//REC/IP2"); 
        
        IVRLog.log(session, getClass(), "recv2 : " + recDto.toJson());
        // getTTSFile 실행하여 결과 반환
        return recDto;
    }
    
}
