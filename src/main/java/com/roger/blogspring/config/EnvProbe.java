package com.roger.blogspring.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.FileWriter;
import java.io.IOException;

@Component
@Lazy(false)
public class EnvProbe {

    private Environment environment;

    @Autowired
    public void setEnvironment(Environment environment) {
        // #region agent log
        try (FileWriter fw = new FileWriter("D:\\java\\idea-projects\\BlogSpring\\debug-ff9537.log", true)) {
            fw.write("{\"sessionId\":\"ff9537\",\"runId\":\"pre-fix\",\"hypothesisId\":\"P1\",\"location\":\"EnvProbe.java:20\",\"message\":\"EnvProbe.setEnvironment called\",\"data\":{\"paramNull\":" + (environment == null ? "true" : "false") + "},\"timestamp\":" + System.currentTimeMillis() + "}\n");
        } catch (IOException e) {
            // ignore logging errors
        }
        // #endregion
        this.environment = environment;
    }

    @PostConstruct
    public void init() {
        // #region agent log
        try (FileWriter fw = new FileWriter("D:\\java\\idea-projects\\BlogSpring\\debug-ff9537.log", true)) {
            fw.write("{\"sessionId\":\"ff9537\",\"runId\":\"pre-fix\",\"hypothesisId\":\"P2\",\"location\":\"EnvProbe.java:32\",\"message\":\"EnvProbe.init called\",\"data\":{\"environmentFieldNull\":" + (environment == null ? "true" : "false") + "},\"timestamp\":" + System.currentTimeMillis() + "}\n");
        } catch (IOException e) {
            // ignore logging errors
        }
        // #endregion
    }
}

