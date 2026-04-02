package bpapi.controller;

import java.io.IOException;
import java.lang.reflect.Type;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;
import org.w3c.dom.Document;
import bpapi.dto.HeaderDto;
import bpapi.dto.IVRRequestDto;
import bpapi.log.IVRLog;
import bpapi.log.LogContext;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.tts.TTSConfig;
import bpapi.util.BPutil;

@RestControllerAdvice
public class IVRRequestBodyAdvice implements RequestBodyAdvice {
	
	@Override
	public boolean supports(MethodParameter methodParameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
		return true;
	}

	@Override
	public HttpInputMessage beforeBodyRead(HttpInputMessage inputMessage, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) throws IOException {
		return inputMessage;
	}

	@Override
	public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
		
		HeaderDto header = null;
		
		if(body instanceof HeaderDto) {
			
			header =(HeaderDto) body;
			
		}else if(body instanceof IVRRequestDto) {
			
			IVRRequestDto dto = (IVRRequestDto) body;
			header = dto.getHeader();
			
		}else {
			// do nothing.
			return body;
		}
						
		IVRSession session = IVRSessionManager.getSession(header);

		// new IVRSession 
		if(session == null) {
			
			try {
				session = new IVRSession(header);
				
				// register IVRConfig
				Document ivrConfig = BPutil.getIvrConfig();
				session.setIVRConfig(ivrConfig);
				
				// TTSConfig ttsConfig
				TTSConfig ttsConfig = new TTSConfig(BPutil.getElement(ivrConfig, "//TTS"));
				session.setTTSConfig(ttsConfig);
				
				// LogContext
				LogContext logContext = IVRSessionManager.getLogContext(ivrConfig);
				
				session.setLogContext(logContext);
				
				//250905 세션생성시간 추가 (세션 종료 예외처리시 ERS CALL startTime 을 못가져오는 현상처리용)
				session.setMakeSessionTime();
				
				IVRSessionManager.setSession(header, session);
				IVRLog.log(session, getClass(), "CALL START");
				IVRLog.log(session, getClass(), "NEW SESSION:" + session.getHeader().getUcid());
				
			} catch (Exception e) {
				IVRLog.error(getClass(), "cannot load IVRCONFIG.xml. " + e.toString(), e);
			}
			
		}else {
			session.updateServiceCode(header);
			session.updateLastAccessTime();
//			IVRLog.log(getClass(), "EXISTING SESSION:" + session);
		}
		
		// JONG TEST 운영 실행 시 로직 삭제 필수
		if(session != null) {
			if(! session.getHeader().getAni().equals(header.getAni())) {
				session.updateAni(header.getAni());
				session.updateDnis(header.getDnis());
				IVRLog.log(session, IVRSessionManager.class, "NEW SESSION: 상담사 호전환 연결 : "+header.getAni());
				IVRLog.log(session, IVRSessionManager.class, "NEW SESSION: 상담사 호전환 연결 : "+header.getDnis());
			}
		}
				
		return body;
	}

	@Override
	public Object handleEmptyBody(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
		return body;
	}
}
