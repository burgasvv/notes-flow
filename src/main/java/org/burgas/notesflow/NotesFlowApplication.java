package org.burgas.notesflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class NotesFlowApplication {

    static void main(String[] args) {
        SpringApplication.run(NotesFlowApplication.class, args);
    }

}
