package library;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;

@RestController @Profile({"demo","book"})
class Catalog {
 private final Books books;
 private final Categories categories;
 private final Loans loans;
 private final Holds holds;
 Catalog(Books b,Categories c,Loans l,Holds h){books=b;categories=c;loans=l;holds=h;}
 record Details(@NotBlank String title,@NotBlank String author,@NotNull Long categoryId,@Min(1) int copies){}
 record Label(@NotBlank String name){}
 @GetMapping("/api/books") List<Book> all(@RequestParam(defaultValue="") String q){
  return books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q,q);
 }
 @GetMapping("/api/categories") List<Category> list(){return categories.findAll();}
 @PostMapping("/api/admin/categories") Category add(@Valid @RequestBody Label label){
  Category c=new Category();c.name=label.name.trim();return categories.save(c);
 }
 @PutMapping("/api/admin/categories/{id}") Category rename(@PathVariable Long id,@Valid @RequestBody Label label){
  Category c=categories.findById(id).orElseThrow();c.name=label.name.trim();return categories.save(c);
 }
 @DeleteMapping("/api/admin/categories/{id}") void removeCategory(@PathVariable Long id){
  if(books.existsByCategoryId(id))throw new IllegalArgumentException("Move books to another category first");
  categories.deleteById(id);
 }
 @PostMapping("/api/admin/books") Book add(@Valid @RequestBody Details d){return save(new Book(),d);}
 @Transactional @PutMapping("/api/admin/books/{id}") Book update(@PathVariable Long id,@Valid @RequestBody Details d){
  return save(books.findLockedById(id).orElseThrow(),d);
 }
 private Book save(Book b,Details d){
  categories.findById(d.categoryId).orElseThrow();
  b.available+=d.copies-b.copies;
  if(b.available<0)throw new IllegalArgumentException("Copies are in use");
  b.copies=d.copies;b.title=d.title.trim();b.author=d.author.trim();b.categoryId=d.categoryId;
  return books.save(b);
 }
 @Transactional @DeleteMapping("/api/admin/books/{id}") void remove(@PathVariable Long id){
  Book b=books.findLockedById(id).orElseThrow();
  if(holds.existsByBookId(id)||loans.existsByBookId(id))throw new IllegalArgumentException("Book has circulation history");
  books.delete(b);
 }
}
