package Com.Vendors.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender emailSender;

    public void sendEmail(String to, String subject, String messageText) {
        SimpleMailMessage message = new SimpleMailMessage();
        System.out.println("myemail"+"------");
        System.out.println("myemail"+to);
        System.out.println("myemail"+"------");
        
        message.setTo(to);
        message.setSubject(subject);
        message.setText(messageText);
        emailSender.send(message);
    }
}
