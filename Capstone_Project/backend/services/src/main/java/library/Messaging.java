package library;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.security.Principal;
import java.util.*;

record Update(Long member,String message){}
@Component @Profile({"issue","reservation"})
record Producer(KafkaTemplate<String,String> kafka){
 @TransactionalEventListener public void send(Update u){kafka.send("library-events",u.member().toString(),u.member()+"|"+u.message());}
}
@Component @Profile("notification")
record Consumer(Notices notices){
 @KafkaListener(topics="library-events",groupId="library-notices")
 public void consume(String payload){
  int i=payload.indexOf('|');
  Inbox.store(notices,new Update(Long.valueOf(payload.substring(0,i)),payload.substring(i+1)));
 }
}
@Component @Profile("demo")
record LocalEvents(Notices notices){
 @org.springframework.context.event.EventListener public void send(Update u){Inbox.store(notices,u);}
}
@RestController @Profile({"demo","notification"})
record Inbox(Notices notices){
 static void store(Notices repo,Update u){
  Notice n=new Notice();n.memberId=u.member();n.message=u.message();repo.save(n);
 }
 @GetMapping("/api/notices") List<Notice> list(Principal p){return notices.findByMemberIdOrderByIdDesc(Long.valueOf(p.getName()));}
}
