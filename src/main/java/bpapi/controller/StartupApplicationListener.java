package bpapi.controller;

import java.io.File;

import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.w3c.dom.Document;

import bpapi.defaultset.IVRDefault;
import bpapi.util.BPutil;
import bpapi.util.XMLHandler;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;

public class StartupApplicationListener implements ApplicationListener<ContextRefreshedEvent> {

	private static final org.slf4j.Logger log = LoggerFactory.getLogger(StartupApplicationListener.class);
	
	public void onApplicationEvent(ContextRefreshedEvent event) {
		
		try {
		
			BPutil.ROOT_DIRECTORY_FILE = Path.of(".").normalize().toFile();
			
			Document ivrConfig = BPutil.getIvrConfig();
			
			String localIP = InetAddress.getLocalHost().getHostAddress();
			String serverName = XMLHandler.getXmlStr(ivrConfig, "//IVRSERVER[@IP='" + localIP + "']/NAME", IVRDefault.IVR_SERVER_NAME);
			String logDir = XMLHandler.getXmlStr(ivrConfig, "//LOG/PATH", IVRDefault.IVR_LOG_PATH);
			
			if(logDir.endsWith(File.separator)) {
				logDir = logDir.substring(0, logDir.length()); // trim last File.separator
			}
			
			String logTarget = XMLHandler.getXmlStr(ivrConfig, "//LOG/TARGET", IVRDefault.IVR_LOG_TARGET);
			Level logLevel = (Level) Level.class.getField(XMLHandler.getXmlStr(ivrConfig, "//LOG/LEVEL", IVRDefault.IVR_LOG_LEVEL)).get(null);

			File logPath = new File(logDir, serverName + ".log");
			
			LoggerContext context = (LoggerContext)LoggerFactory.getILoggerFactory();
			
			PatternLayoutEncoder ple = new PatternLayoutEncoder();
			ple.setContext(context);
			ple.setCharset(StandardCharsets.UTF_8);
			ple.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level %logger{0} - %message%n%throwable{full}");
			ple.start();
			
			if(logTarget.contentEquals("CONSOLE")) {
				
				ConsoleAppender<ILoggingEvent> console = new ConsoleAppender<>();
				console.setName("CONSOLE");
				console.setContext(context);
				
				console.setEncoder(ple);
				console.start();
				
				Logger logger = context.getLogger(Logger.ROOT_LOGGER_NAME);
				logger.setLevel(logLevel);
				logger.detachAndStopAllAppenders();
				logger.addAppender(console);
				
				log.info("LOGGING INITIALIZED TARGET[" + logTarget + "] LEVEL[" + logLevel + "]");
				
			}else {
				
				RollingFileAppender<ILoggingEvent> file = new RollingFileAppender<ILoggingEvent>();
				file.setName("DAILY_FILE");
				file.setContext(context);
				file.setEncoder(ple);
				file.setAppend(true);
				file.setFile(logPath.getAbsolutePath());
				
				TimeBasedRollingPolicy<ILoggingEvent> policy = new TimeBasedRollingPolicy<ILoggingEvent>();
				policy.setContext(context);
				policy.setParent(file);
				policy.setFileNamePattern(logDir + File.separator + serverName + "_%d{yyyyMMdd}.log");
				policy.start();
				
				file.setRollingPolicy(policy);
				file.start();
				
				Logger logger = context.getLogger(Logger.ROOT_LOGGER_NAME);
				logger.setLevel(logLevel);
				logger.detachAndStopAllAppenders();
				logger.addAppender(file);
				
				log.info("LOGGING INITIALIZED TARGET[" + logTarget + "] LEVEL[" + logLevel + "] LOGFILE[" + logPath.getAbsolutePath() + "]");
			}
			
		}catch(Exception e) {
			System.out.println("[FATAL] CANNOT INITIALIZE SLF4J LOGGER :" + e.toString());
		}
	}
}
