package GestionAssurances.sn.service.Interface;

public interface EmailService {

    void sendEmail(String to, String subject, String text);
}
