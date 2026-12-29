package com.iriscampus.student;
import org.junit.jupiter.api.Test;import org.mockito.*;import static org.mockito.Mockito.*;import static org.junit.jupiter.api.Assertions.*;import org.springframework.kafka.core.KafkaTemplate;
class StudentServiceTest {
 @Mock StudentRepository repo; @Mock KafkaTemplate<String,Object> kafka;
 @Test void createPersistsStudentAndPublishesEvent(){MockitoAnnotations.openMocks(this);Student input=new Student("Asha","CSE","asha@example.com");Student saved=new Student("Asha","CSE","asha@example.com");when(repo.save(input)).thenReturn(saved);
 StudentService service=new StudentService(repo,kafka);assertNotNull(service.create(input));verify(repo).save(input);verify(kafka).send(eq("student-events"),anyString(),any(StudentRegisteredEvent.class));}
}