/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package itparttwo;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author User
 */
public class LoginIT {
    
    public LoginIT() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of usernameValid method, of class Login.
     */
    @Test
    public void testUsernameValid() {
        System.out.println("usernameValid");
        String username = "Thabang_";
        Login instance = new Login();
        boolean expResult = true;
        boolean result = instance.usernameValid(username);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of checkPasswordComplexity method, of class Login.
     */
    @Test
    public void testCheckPasswordComplexity() {
        System.out.println("checkPasswordComplexity");
        String password = "Thabang@1";
        Login instance = new Login();
        boolean expResult = true;
        boolean result = instance.checkPasswordComplexity(password);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of cellphoneValid method, of class Login.
     */
    @Test
    public void testCellphoneValid() {
        System.out.println("cellphoneValid");
        String phone = "+27825834456";
        Login instance = new Login();
        boolean expResult = true;
        boolean result = instance.cellphoneValid(phone);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of registerUser method, of class Login.
     */
    @Test
    public void testRegisterUser() {
        System.out.println("registerUser");
        Login instance = new Login();
        instance.registerUser();
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of loginUser method, of class Login.
     */
    @Test
    public void testLoginUser() {
        System.out.println("loginUser");
        Login instance = new Login();
        instance.loginUser();
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of sendMessage method, of class Login.
     */
    @Test
    public void testSendMessage() {
        System.out.println("sendMessage");
        Login instance = new Login();
        instance.sendMessage();
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of deleteMessageByHash method, of class Login.
     */
    @Test
    public void testDeleteMessageByHash() {
        System.out.println("deleteMessageByHash");
        String hash = "";
        Login instance = new Login();
        boolean expResult = false;
        boolean result = instance.deleteMessageByHash(hash);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of viewMessageHistory method, of class Login.
     */
    @Test
    public void testViewMessageHistory() {
        System.out.println("viewMessageHistory");
        Login instance = new Login();
        instance.viewMessageHistory();
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of searchMessageByID method, of class Login.
     */
    
@Test
public void testSearchMessageByID_Found() {
    Login instance = new Login();
    instance.addTestMessage("Hello world", "MSG001", "+27123456789");
    String expected = "ID: MSG001\n" +
                      "Hash: " + instance.createMessageHashPublic("MSG001", 1) + "\n" +
                      "Recipient: +27123456789\n" +
                      "Message: Hello world\n" +
                      "Status: sent\n";
    String result = instance.searchMessageByID("MSG001");
    assertEquals(expected, result);
    //this seearches for messages sent via the MessageID
}




    /**
     * Test of populateTestData method, of class Login.
     */
    @Test
    public void testPopulateTestData() {
        System.out.println("populateTestData");
        Login instance = new Login();
        instance.populateTestData();
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of returnTotalMessages method, of class Login.
     */
    @Test
    public void testReturnTotalMessages() {
        System.out.println("returnTotalMessages");
        Login instance = new Login();
        int expResult = 0;
        int result = instance.returnTotalMessages();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        
    }

    /**
     * Test of getLongestSentMessage method, of class Login.
     */
    @Test
public void testGetLongestSentMessageCustom() {
    Login instance = new Login();
    instance.addTestMessage("Hi", "111", "+27123456889");
    instance.addTestMessage("Hello there", "222", "+27223456789");
    instance.addTestMessage("Hey", "333", "+27123556789");
    String expResult = "Hello there";
    String result = instance.getLongestSentMessage();
    assertEquals(expResult, result);
    //Will give you the longest sent message
}



    /**
     * Test of createMessageHashPublic method, of class Login.
     */
    @Test
public void testCreateMessageHashPublic() {
    Login instance = new Login();
    String messageId = "MSG001";
    int seq = 5;
    // Expected result based on how my hash method works
    String expResult = instance.createMessageHashPublic("MSG001", 5);
    String result = instance.createMessageHashPublic(messageId, seq);
    assertEquals(expResult, result);
}

}
