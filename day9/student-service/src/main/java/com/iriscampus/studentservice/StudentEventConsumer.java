package com.iriscampus.studentservice;
import org.springframework.kafka.annotation.KafkaListener;import org.springframework.stereotype.Component;
@Component public class StudentEventConsumer {
 @KafkaListener(topics="student-events",groupId="iris-student-events")
 public void receive(String event){System.out.println("Kafka student-events received: "+event);}
}