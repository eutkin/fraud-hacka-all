package com.github.eutkin.sakuga.out;

import com.github.eutkin.sakuga.logging.Logging;
import io.micronaut.context.annotation.Requires;
import jakarta.inject.Singleton;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.message.ObjectMessage;

import java.util.Map;

import static com.github.eutkin.sakuga.logging.Logging.logging;

@Singleton
@Requires(missingBeans = Sender.class)
@Log4j2
public class LoggingSender implements Sender {

    @Override
    public void send(Map<String, Object> out) {
        Logging.LogRecord logR = logging("Dummy sender");
        out.forEach(logR::with);
        logR.level(log.atInfo());
    }
}
