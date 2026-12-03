package com.iris.pca;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class IrisPcaApplication {
    public static void main(String[] args) {
        new SpringApplicationBuilder(IrisPcaApplication.class)
                .headless(false)
                .run(args);
    }
}
