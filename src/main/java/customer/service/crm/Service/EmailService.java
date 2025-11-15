package customer.service.crm.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
	@Autowired	
	private JavaMailSender MailSender;
	@Value("${spring.mail.properties.mail.smtp.from}")
	private String fromEmail;
	
	public void sendWelcomeEmail(String toEmail , String name) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromEmail);
		message.setTo(toEmail);
		message.setSubject("Welcome to our platform");
		message.setText("Hello "+name+", \n\n Thanks for registering with us!" );
		MailSender.send(message);
	}
	
	public void sendResetOtp(String toEmail , String otp) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromEmail);
		message.setTo(toEmail);
		message.setSubject("Password Reset OTP");
		message.setText("Your OTP for resetting your password id "+otp+ ". Use this OTP to proceed with reset OTP");
		MailSender.send(message);
		
	}
	public void sendOtp(String toEmail , String otp) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromEmail);
		message.setTo(toEmail);
		message.setSubject("Account Verfication OTP");
		message.setText("Your OTP: "+otp+","+ "\n\n verify the account using the OTP. \n\n Thank you!" );
		MailSender.send(message);
	}
	

}
