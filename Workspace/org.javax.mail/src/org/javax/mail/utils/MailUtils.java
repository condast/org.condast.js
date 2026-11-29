package org.javax.mail.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import org.condast.commons.data.user.ILoginUser;
import org.condast.commons.data.util.LoginData;
import org.condast.commons.parser.AbstractResourceParser;
import org.condast.commons.project.IConfig;
import org.condast.commons.strings.StringStyler;

/**
 * @See: https://www.baeldung.com/java-email
 * @author info
 *
 */
public class MailUtils {

	public static final String S_RESOURCE_CONFIRM = "/resources/confirmation.txt";
	public static final String S_RESOURCE_CONFIRM_CODE = "/resources/confirmcode.txt";
	public static final String S_RESOURCE_FORGOT_PASSWORD_CODE = "/resources/forgot.txt";

	public static final String S_PLEASE_CONFIRM_TITLE = "Please Confirm your Registration:";
	public static final String S_PLEASE_CONFIRM_LOGIN_TITLE = "Please Confirm your Login:";
	public static final String S_PASSWORD_RECOVERY_TITLE = "Password Recovery:";

	public static final String S_DEFAULT_MAIL_RESOURCE = "/resources/mail.properties";

	public enum MailUnitNames{
		CONDAST_MAIL_GMAIL,
		CONDAST_MAIL_AUTH;

		@Override
		public String toString() {
			return StringStyler.styleToProperty( this.name());
		}
	}
	
	public enum MailProperties{
		AUTH,
		STARTTLS,
		HOST,
		PORT,
		SSL_TRUST,
		USER,
		PASSWORD;

		@Override
		public String toString() {
			String str = "mail.smtp.";
			switch( this ) {
			case SSL_TRUST:
				str += "ssl.trust"; 
				break;
			case STARTTLS:
				str += "starttls.enable"; 
				break;
			case HOST:
			case USER:
			case PASSWORD:
				str += name().toLowerCase();
				break;
			default:
				String lower = name().toLowerCase();
				str += lower;
				break;
			}
			return str;
		}
		
		public static MailProperties getProperty( String str ) {
			String check = str.trim().toLowerCase();
			for( MailProperties mp: values()) {
				if( mp.toString().equals(check))
					return mp;
			}
			return null;
		}
	}
	
	private enum Parameters{
		NAME,
		CONFIRMATION,
		CONFIRM_CODE,
		FORGOTTEN,
		DOMAIN;

		@Override
		public String toString() {
			return StringStyler.prettyString( super.toString());
		}
		
		public static Parameters getParameter( String str ){
			return Parameters.valueOf( StringStyler.styleToEnum(str));
		}
	}

	public MailUtils() {
		super();
	}

	public static String sendConfirmationdMail( LoginData login, String domain, boolean debug  ) throws Exception {
		String unitName = MailUtils.MailUnitNames.CONDAST_MAIL_GMAIL.toString(); 
		Properties properties = MailUtils.createProperties(unitName,MailUtils.class.getResourceAsStream(MailUtils.S_DEFAULT_MAIL_RESOURCE));
		if( debug ) {
			properties.setProperty("mail.debug", "true");
			properties.setProperty("mail.debug.auth", "false");
		}
		Dispatcher dispatcher = Dispatcher.getInstance();
		dispatcher.augmentProperties(domain, properties);
		
		InputStream confirmText = MailUtils.class.getResourceAsStream(MailUtils.S_RESOURCE_CONFIRM);
		return sendConfirmRegistrationMail(confirmText, properties, login, login.getEmail(), domain);
	}

	public static String sendConfirmationdMail( InputStream in, Properties properties, LoginData login, String domain, long confirmation ) throws Exception {
		return sendConfirmRegistrationMail(in, properties, login, login.getEmail(), domain);
	}

	public static String sendConfirmationdMail( InputStream in, Properties properties, LoginData login, String recipient, String domain, long confirmation ) throws Exception {
		return sendConfirmRegistrationMail(in, properties, login, recipient, domain);
	}

	public static String sendConfirmRegistrationMail( InputStream in, Properties props, LoginData user, String recipient, String domain ) throws Exception {
		String msg = createConfirmCodeMail( in, user, domain);
		sendMail( props, recipient, S_PLEASE_CONFIRM_TITLE, msg);
		return msg;
	}

	public static String sendConfirmRegistrationMail( InputStream in, Properties props, ILoginUser user, String domain ) throws Exception {
		String msg = createConfirmCodeMail( in, user, domain);
		sendMail( props, user.getEmail(), S_PLEASE_CONFIRM_TITLE, msg);
		return msg;
	}

	public static void sendConfirmCodeMail( InputStream in, Properties props, ILoginUser user, String domain ) throws Exception {
		String msg = createConfirmCodeMail( in, user, domain);
		sendMail( props, user.getEmail(), S_PLEASE_CONFIRM_LOGIN_TITLE, msg);
	}

	public static void sendForgotPasswordMail( InputStream in, Properties props, ILoginUser user, String domain ) throws Exception {
		String msg = createForgotPasswordMail( in, user, domain);
		sendMail(props, user.getEmail(), S_PASSWORD_RECOVERY_TITLE, msg);
	}

	public static Properties createProperties( String unitName, InputStream in ) {
		Properties props = new Properties();
		try {
			props.load(in);
			Dispatcher dispatcher = Dispatcher.getInstance();
			dispatcher.augmentProperties(unitName, props);
		}
		catch( Exception ex ) {
			ex.printStackTrace();
		}
		finally {
		}
		return props;
	}

	public static void sendMail( Properties props, String recipient, String subject, String msg ) throws AddressException, MessagingException {		
		Thread.currentThread().setContextClassLoader( MailUtils.class.getClassLoader() );
		String user = props.getProperty(MailProperties.USER.toString());		
		Session session = Session.getInstance(props, new Authenticator() {
		    @Override
		    protected PasswordAuthentication getPasswordAuthentication() {
		        return new PasswordAuthentication(user, props.getProperty( MailProperties.PASSWORD.toString()));
		    }
		});
		Message message = new MimeMessage(session);
		message.setFrom(new InternetAddress( user ));
		message.setRecipients(
		  Message.RecipientType.TO, InternetAddress.parse( recipient ));
		message.setSubject( subject );

		MimeBodyPart mimeBodyPart = new MimeBodyPart();
		mimeBodyPart.setContent(msg, "text/html; charset=utf-8");

		Multipart multipart = new MimeMultipart();
		multipart.addBodyPart(mimeBodyPart);
		message.setContent(multipart);
		Transport.send(message);
	}
	
	public static String createConfirmCodeMail( InputStream inp, LoginData user, String domain ) throws IOException {
		FileParser parser = new FileParser( user , domain, user.getSecurity());
		return parser.parse( inp );
	}

	public static String createConfirmCodeMail( InputStream inp, ILoginUser user, String domain ) throws IOException {
		FileParser parser = new FileParser( new LoginData( user ), domain, user.getSecurity());
		return parser.parse( inp );
	}

	public static String createForgotPasswordMail( InputStream inp, ILoginUser user, String domain ) throws IOException {
		FileParser parser = new FileParser( new LoginData( user ), domain, user.getSecurity());
		return parser.parse( inp);
	}

	private static class FileParser extends AbstractResourceParser{

		private long confirmation;
		private LoginData login;
		private String domain;
				
		public FileParser(LoginData login, String domain, long confirmation) {
			super();
			this.confirmation = confirmation;
			this.login = login;
			this.domain = domain;
		}

		@Override
		protected String onAppendEOL() {
			return "<BR>";
		}

		@Override
		protected String onHandleTitle(String subject, Attributes attr) {
			String result = null;
			switch( attr ){
			case HTML:
				result = "Condast Mail";
				break;
			case PAGE:
				result = "Condast Mail";
				break;
			default:
				break;
			}
			return result;
		}

		//TODO
		@Override
		protected String onHandleLabel(String id, Attributes attr) {
			String result = null;
			Dispatcher dispatcher = Dispatcher.getInstance();
			IConfig config = dispatcher.getConfig();
			String path = config.getServerContext() + domain;
			switch( Parameters.getParameter(id)) {
			case NAME:
				result = login.getNickName();
				break;
			case CONFIRMATION:
				result = "<a href=" + path + "/auth/confirm-registration?confirm=" + this.confirmation + ">confirm</a>";
				break;
			case CONFIRM_CODE:
				result = "<a href=" + path + "/auth/confirm?confirm=" + this.confirmation + ">confirm login</a>";
				break;
			case FORGOTTEN:
				result = "<a href=" + path + "/restore-password?confirm=" + this.confirmation + ">restore password</a>";
				break;
			case DOMAIN:
				result = domain;
				break;
			default:
				break;
			}
			return result;
		}

		@Override
		protected String onCreateLink(String link, String url, String arguments) {
			return null;
		}

		@Override
		protected String getToken() {
			return String.valueOf(-1);
		}

		@Override
		protected String onHandleApplication() {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		protected String onHandleBody(String body, Attributes attr) {
			// TODO Auto-generated method stub
			return null;
		}		
	}

	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return super.toString();
	}

}
