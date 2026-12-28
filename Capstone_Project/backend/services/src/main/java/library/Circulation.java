package library;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import java.util.*;
import java.time.LocalDate;

abstract class Desk {
 final Books books; final Loans loans; final Holds holds; final ApplicationEventPublisher events;
 Desk(Books b,Loans l,Holds h,ApplicationEventPublisher e){books=b;loans=l;holds=h;events=e;}
 static boolean admin(Authentication a){return a.getAuthorities().stream().anyMatch(g->g.getAuthority().equals("SCOPE_LIBRARIAN"));}
 static Long uid(Authentication a){return Long.valueOf(a.getName());}
 Hold active(Long id){
  Hold h=holds.findLockedById(id).orElseThrow();
  if(!h.status.equals("RESERVED"))throw new IllegalArgumentException("Reservation is closed");
  return h;
 }
}
@RestController @Profile({"demo","reservation"})
class Circulation extends Desk {
 Circulation(Books b,Loans l,Holds h,ApplicationEventPublisher e){super(b,l,h,e);}
 @GetMapping("/api/holds") List<Hold> holds(Authentication a){return admin(a)?holds.findAll():holds.findByMemberId(uid(a));}
 @Transactional @PostMapping("/api/holds/{bookId}") Hold reserve(@PathVariable Long bookId,Authentication a){
  Book b=books.findLockedById(bookId).orElseThrow();
  Long member=uid(a);
  if(b.available<=0)throw new IllegalArgumentException("No available copies");
  if(holds.existsByBookIdAndMemberIdAndStatus(bookId,member,"RESERVED")||loans.existsByBookIdAndMemberIdAndReturnedIsNull(bookId,member))
   throw new IllegalArgumentException("You already have this title");
  b.available--;
  Hold h=new Hold();h.memberId=member;h.bookId=bookId;
  events.publishEvent(new Update(member,"Ready for pickup · "+b.title));
  return holds.save(h);
 }
 @Transactional @DeleteMapping("/api/holds/{id}") void cancel(@PathVariable Long id,Authentication a){
  Hold h=active(id);
  if(!admin(a)&&!h.memberId.equals(uid(a)))throw new IllegalArgumentException("Not your reservation");
  books.findLockedById(h.bookId).orElseThrow().available++;
  h.status="CANCELLED";
  events.publishEvent(new Update(h.memberId,"Reservation cancelled #"+id));
 }
}
@RestController @Profile({"demo","issue"})
class IssueDesk extends Desk {
 IssueDesk(Books b,Loans l,Holds h,ApplicationEventPublisher e){super(b,l,h,e);}
 @GetMapping("/api/loans") List<Loan> loans(Authentication a){return admin(a)?loans.findAll():loans.findByMemberId(uid(a));}
 @Transactional @PostMapping("/api/admin/issue/{id}") Loan issue(@PathVariable Long id){
  Hold h=active(id);h.status="COLLECTED";
  Loan l=new Loan();l.memberId=h.memberId;l.bookId=h.bookId;
  events.publishEvent(new Update(l.memberId,"Collected · "+books.findById(l.bookId).orElseThrow().title+" · due "+l.due));
  return loans.save(l);
 }
 @Transactional @PostMapping("/api/admin/return/{id}") Loan checkIn(@PathVariable Long id){
  Loan l=loans.findLockedById(id).orElseThrow();
  if(l.returned!=null)throw new IllegalArgumentException("Already returned");
  l.returned=LocalDate.now();
  Book b=books.findLockedById(l.bookId).orElseThrow();b.available++;
  events.publishEvent(new Update(l.memberId,"Returned · "+b.title+" · fine ₹"+l.getFine()));
  return l;
 }
}
@RestController @Profile({"demo","fine"})
record Reports(Loans loans,Books books,Holds holds){
 @GetMapping("/api/fines") Map<String,Long> fine(Authentication a){
  return Map.of("total",loans.findByMemberId(Circulation.uid(a)).stream().mapToLong(Loan::getFine).sum());
 }
 @GetMapping("/api/admin/reports") Map<String,Long> report(){
  var all=loans.findAll();
  return Map.of("Titles",books.count(),"Reserved",holds.findAll().stream().filter(h->h.status.equals("RESERVED")).count(),
   "On loan",all.stream().filter(l->l.returned==null).count(),"Returned",all.stream().filter(l->l.returned!=null).count(),
   "Overdue",all.stream().filter(l->l.returned==null&&l.getFine()>0).count(),"Fines (INR)",all.stream().mapToLong(Loan::getFine).sum());
 }
}
