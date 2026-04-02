package bpapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bpapi.dto.HeaderDto;
import bpapi.session.IVRSessionManager;

@RestController
@RequestMapping("/call")
public class CallStartEndController {
	
	@PostMapping("/start") 
	public ResponseEntity<Void> callStart(@RequestBody HeaderDto header){
		
		return ResponseEntity.status(HttpStatus.OK).build();
	}
	
	@PostMapping("/end") 
	public ResponseEntity<Void> callEnd(@RequestBody HeaderDto header){
		
		IVRSessionManager.removeSession(header);
		return ResponseEntity.status(HttpStatus.OK).build();
	}
}
