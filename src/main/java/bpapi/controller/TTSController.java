package bpapi.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import bpapi.bpservice.KSC5601Service;
import bpapi.bpservice.TTSService;
import bpapi.dto.KscDto;
import bpapi.dto.TTSDto;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.tts.TTSServer;

@RestController
@RequestMapping("/tts")
@ResponseBody
public class TTSController {

    @PostMapping("/maketts")
    public TTSDto generateTTS(@RequestBody TTSDto ttsDto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(ttsDto.getHeader());
    	
        // JSON 데이터에서 필요한 값 추출

		//########테스트 코드 
	//    long startTime = System.currentTimeMillis();
        //########
	
        TTSService.getTTSFile(ttsDto); 
        
        //###############테스트코드 [3] 종료 시간 기록 (ms 단위)
  //      long endTime = System.currentTimeMillis();
  //      long duration = endTime - startTime;
//		IVRLog.log(session, TTSService.class, "########TTS seesionID : ["+ttsDto.getHeader().getUcid()+"]TTS maketts 종료 시간 " + duration + "밀리초 (ms)]");
		//#################
		
       // IVRLog.log(session, getClass(), ttsDto.toJson());
        // getTTSFile 실행하여 결과 반환
        return ttsDto;
    }
    
    
    @PostMapping("/ksctts")
    public KscDto kscTTS(@RequestBody KscDto request) {
        // JSON 데이터에서 필요한 값 추출
    	KscDto responseDto = new KscDto();
        responseDto= KSC5601Service.getTTSMent(request); 
        // getTTSFile 실행하여 결과 반환
        return responseDto;
    }
    
}