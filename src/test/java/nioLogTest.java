import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class nioLogTest {

    private static final String LOG_PATH = "C:\\BP_LOG\\logs\\nio\\";
    private static final int THREAD_COUNT = 500;

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        long start = System.currentTimeMillis();

        
        System.out.println("시작 : [" + start + "]");
        for (int i = 0; i < THREAD_COUNT; i++) {
            int threadId = i;
            executor.submit(() -> writeLog(threadId, "로그 테스트 중 - Thread " + threadId));
        }

        executor.shutdown();
        long end = System.currentTimeMillis();
        System.out.println("종료 : ["+ end + "], 걸린시간 : [" +(end-start)+"ms]");
    }

    public static synchronized void writeLog(int threadId, String message) {
        String logFileName = LOG_PATH + "log_" + threadId + ".log";

        try (FileChannel fileChannel = FileChannel.open(
                Paths.get(logFileName),
                StandardOpenOption.WRITE,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            byte[] data = (message + System.lineSeparator()).getBytes();
            ByteBuffer buffer = ByteBuffer.wrap(data);

            fileChannel.position(fileChannel.size());
            fileChannel.write(buffer);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}