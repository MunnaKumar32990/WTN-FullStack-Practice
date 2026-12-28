package library;
import jakarta.persistence.*;
import org.springframework.data.jpa.repository.*;
import java.time.*;
import java.util.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@MappedSuperclass
abstract class Row {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
}
@Entity class Member extends Row {
 @Column(unique=true) public String email;
 public String name,role;
 @JsonIgnore public String hash;
}
@Entity class Category extends Row {
 @Column(unique=true) public String name;
}
@Entity class Book extends Row {
 public String title,author;
 public Long categoryId;
 public int copies,available;
}
@Entity class Hold extends Row {
 public Long memberId,bookId;
 public String status="RESERVED";
 public LocalDate placed=LocalDate.now();
}
@Entity class Loan extends Row {
 public Long memberId,bookId;
 public LocalDate issued=LocalDate.now(),due=issued.plusDays(14),returned;
 public long getFine(){return Fees.amount(due,returned==null?LocalDate.now():returned);}
}
@Entity class Notice extends Row {
 public Long memberId;
 public String message;
}
interface Members extends JpaRepository<Member,Long>{
 Optional<Member> findByEmail(String email);
}
interface Categories extends JpaRepository<Category,Long>{}
interface Books extends JpaRepository<Book,Long>{
 boolean existsByCategoryId(Long id);
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Book> findLockedById(Long id);
 List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title,String author);
}
interface Holds extends JpaRepository<Hold,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Hold> findLockedById(Long id);
 List<Hold> findByMemberId(Long id);
 boolean existsByBookId(Long id);
 boolean existsByBookIdAndMemberIdAndStatus(Long book,Long member,String status);
}
interface Loans extends JpaRepository<Loan,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Loan> findLockedById(Long id);
 List<Loan> findByMemberId(Long id);
 boolean existsByBookId(Long id);
 boolean existsByBookIdAndMemberIdAndReturnedIsNull(Long book,Long member);
}
interface Notices extends JpaRepository<Notice,Long>{List<Notice> findByMemberIdOrderByIdDesc(Long id);}
class Fees {
 static long amount(LocalDate due,LocalDate end){return Math.max(0,end.toEpochDay()-due.toEpochDay())*5;}
}
