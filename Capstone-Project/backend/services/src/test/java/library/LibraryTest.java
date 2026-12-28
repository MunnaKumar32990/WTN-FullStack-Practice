package library;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.TestingAuthenticationToken;

class LibraryTest {
 @Test void fineBoundaries(){
  var due=LocalDate.of(2026,12,31);
  assertEquals(0,Fees.amount(due,due.minusDays(1)));
  assertEquals(0,Fees.amount(due,due));
  assertEquals(15,Fees.amount(due,due.plusDays(3)));
 }
 @Test void unavailableBookDoesNotCreateReservation(){
  Books books=mock(Books.class);
  Holds holds=mock(Holds.class);
  when(books.findLockedById(1L)).thenReturn(Optional.of(new Book()));
  var service=new Circulation(books,mock(Loans.class),holds,mock(ApplicationEventPublisher.class));
  assertThrows(IllegalArgumentException.class,()->service.reserve(1L,new TestingAuthenticationToken("2","")));
  verifyNoInteractions(holds);
 }
}
