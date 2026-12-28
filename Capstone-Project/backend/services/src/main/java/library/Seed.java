package library;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Component @Profile({"demo","auth"})
record Seed(Members users,Books books,Categories categories,BCryptPasswordEncoder passwords,
 @Value("${ADMIN_PASSWORD}") String password) implements CommandLineRunner {
 public void run(String... args){
  if(users.count()==0){
   Member m=new Member();m.role="LIBRARIAN";m.name="Library Desk";m.email="desk@library.test";
   m.hash=passwords.encode(password);users.save(m);
  }
  if(categories.count()!=0||books.count()!=0)return;
  for(String line:new String[]{"Programming|Java Programming|Herbert Schildt|Effective Java|Joshua Bloch|Clean Code|Robert C. Martin","Science|Cosmos|Carl Sagan|A Brief History of Time|Stephen Hawking|The Selfish Gene|Richard Dawkins","Fiction|The Guide|R. K. Narayan|Pride and Prejudice|Jane Austen|The Time Machine|H. G. Wells"}){
   String[] parts=line.split("[|]");
   Category c=new Category();c.name=parts[0];categories.save(c);
   for(int i=1;i<parts.length;i+=2){
    Book b=new Book();b.categoryId=c.id;b.title=parts[i];b.author=parts[i+1];b.copies=b.available=i+1;books.save(b);
   }
  }
 }
}
