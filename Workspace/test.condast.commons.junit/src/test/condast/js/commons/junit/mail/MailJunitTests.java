package test.condast.js.commons.junit.mail;

import java.util.logging.Logger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.condast.commons.data.util.LoginData;
import org.javax.mail.utils.MailUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.osgi.framework.FrameworkUtil;

public class MailJunitTests {

	public static final String S_TEST_CONTEXT = "TestContext";
	public static final String S_TEST_NICKNAME = "testkeesp";
	public static final String S_TEST_PASSWORD = "MyTestPassword";
	public static final String S_TEST_EMAIL = "info@condast.com";

	private Logger logger = Logger.getLogger(this.getClass().getName());
	
	@BeforeAll
	static void initialise() {
		// Initialise shared test resources
	}

	@BeforeEach
	void setUp() {
	    logger.info(() -> "Functional bundle: "
	            + FrameworkUtil.getBundle(MailUtils.class));

	    logger.info(() -> "Test bundle: "
	            + FrameworkUtil.getBundle(getClass()));

	    logger.info(() -> "Functional class loader: "
	            + MailUtils.class.getClassLoader());

	    logger.info(() -> "Test class loader: "
	            + getClass().getClassLoader());

	    logger.info(() -> "Thread context class loader: "
	            + Thread.currentThread().getContextClassLoader());
	}
	@Test
	@DisplayName("Verify expected functionality for mailing")
	void testMailUtils() {
		boolean result = false;
		try {
			LoginData ld = new LoginData( S_TEST_NICKNAME, S_TEST_PASSWORD, S_TEST_EMAIL);
			
			MailUtils.sendConfirmationdMail(ld, S_TEST_CONTEXT, true );
			result = true;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		// Assert
		assert(result);
	}

	@AfterEach
	void tearDown() {
		// Clean up individual test resources
	}

	@AfterAll
	static void dispose() {
		// Release shared test resources
	}
}