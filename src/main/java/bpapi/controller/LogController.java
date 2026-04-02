package bpapi.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import bpapi.dto.LogDto;
import bpapi.log.IVRLog;
import bpapi.log.LogType;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;


@RestController
@ResponseBody 
public class LogController {
	
	@PostMapping("/log")
	public ResponseEntity<String> receiveLog(@RequestBody LogDto logDto) {
        
		IVRSession session = IVRSessionManager.getSession(logDto.getHeader());
		LogType logType = null;
		
		try {
			logType = LogType.valueOf(logDto.getLogType());
		}catch(Exception ignore) {
			logType = LogType.CALL;
		}

		IVRLog.log(session, logDto.getDepth(), getClass(), logType, logDto.getLog());
        
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);
		
        return new ResponseEntity<>("OK", headers, HttpStatus.OK);
    }
}