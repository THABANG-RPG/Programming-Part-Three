package itparttwo;

import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.Random;





public class Login {

    // User account fields
    private String registeredUserName;
    private String registeredPassword;
    private String firstName;
    private String secondName;
    private String registeredCellNumber; // +27XXXXXXXXX

    
    private final ArrayList<String> sentMessages = new ArrayList<>();
    private final ArrayList<String> uniqueMessageIds = new ArrayList<>();
    private final ArrayList<String> hashIds = new ArrayList<>();
    private final ArrayList<String> recipientPhones = new ArrayList<>();
    private final ArrayList<String> messageStatuses = new ArrayList<>(); // "sent", "delivered", "read"
    private final ArrayList<String> messageHistory = new ArrayList<>(); //  history entries

    // Stored / Disregarded (optional arrays)
    private final ArrayList<String> storedMessages = new ArrayList<>();
    private final ArrayList<String> disregardedMessages = new ArrayList<>();

    // Contacts
    private final ArrayList<String> contactList = new ArrayList<>();
    private final ArrayList<String> blockedContacts = new ArrayList<>();

    // ID generator
    private final Random random = new Random();
    Object sentMessage;

    // -------------------------
    // Validation helpers
    // -------------------------
    public boolean usernameValid(String username) {
        if (username == null) return false;
        return username.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[_]).{5,}$");
    }

    public boolean checkPasswordComplexity(String password) {
        if (password == null) return false;
        // Upper + lower + digit + special char, min 6
        return password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%!]).{6,}$");
    }

    public boolean cellphoneValid(String phone) {
        if (phone == null) return false;
        return phone.matches("^\\+27[0-9]{9}$");
    }

    // -------------------------
    // ID & Hash generation
    // -------------------------
    private String generateMessageId() {
        String id;
        do {
            int first = random.nextInt(9) + 1; 
            int rest = random.nextInt(1_000_000_000);
            id = first + String.format("%09d", rest);
        } while (uniqueMessageIds.contains(id));
        return id;
    }

    private String createMessageHash(String messageId, int seqNumber) {
        
        String prefix = messageId.length() >= 2 ? messageId.substring(0, 2) : messageId;
        return prefix + ":" + seqNumber;
    }

    // -------------------------
    // Registration & Login
    // -------------------------
    public void registerUser() {
        firstName = JOptionPane.showInputDialog(null, "Enter your first name:");
        if (firstName == null) return;
        secondName = JOptionPane.showInputDialog(null, "Enter your second name:");
        if (secondName == null) return;

        String user;
        do {
            user = JOptionPane.showInputDialog(null, "Enter username (must include Uppercase, lowercase, underscore):");
            if (user == null) return;
            if (!usernameValid(user)) {
                JOptionPane.showMessageDialog(null, "Invalid username. Must contain uppercase, lowercase and underscore and be at least 5 chars.");
            }
        } while (!usernameValid(user));
        registeredUserName = user;

        String password;
        do {
            password = JOptionPane.showInputDialog(null, "Enter password (Upper, lower, digit, special char, min 6):");
            if (password == null) return;
            if (!checkPasswordComplexity(password)) {
                JOptionPane.showMessageDialog(null, "Password not strong enough.");
            }
        } while (!checkPasswordComplexity(password));
        registeredPassword = password;

        String cell;
        do {
            cell = JOptionPane.showInputDialog(null, "Enter cellphone number (+27XXXXXXXXX):");
            if (cell == null) return;
            if (!cellphoneValid(cell)) {
                JOptionPane.showMessageDialog(null, "Invalid cellphone format. Use +27XXXXXXXXX");
            }
        } while (!cellphoneValid(cell));
        registeredCellNumber = cell;

        JOptionPane.showMessageDialog(null, "Registration successful for " + firstName + " " + secondName);
    }

    public void loginUser() {
        if (registeredUserName == null || registeredPassword == null) {
            JOptionPane.showMessageDialog(null, "No account found — register first.");
            return;
        }

        String user = JOptionPane.showInputDialog(null, "Enter username:");
        if (user == null) return;
        String pass = JOptionPane.showInputDialog(null, "Enter password:");
        if (pass == null) return;

        if (user.equals(registeredUserName) && pass.equals(registeredPassword)) {
            JOptionPane.showMessageDialog(null, "Welcome " + firstName + " " + secondName);
            mainMenu();
        } else {
            JOptionPane.showMessageDialog(null, "Incorrect credentials.");
        }
    }

    // -------------------------
    // Main menu (JOptionPane)
    // -------------------------
    private void mainMenu() {
        boolean running = true;

        while (running) {
            String[] options = {
                    "Send Messages",
                    "Manage Contacts",
                    "Message History",
                    "Delete Message by Hash",
                    "Mark Message Delivered/Read",
                    "View Longest Sent Message",
                    "Search Message by ID",
                    "Populate Test Data",
                    "Exit",
                    

            };

            int choice = JOptionPane.showOptionDialog(null, "Choose an option", "Main Menu",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

            switch (choice) {
                case 0 -> sendMessage();
                case 1 -> manageContactsMenu();
                case 2 -> viewMessageHistory();
                case 3 -> deleteMessageByHashMenu();
                case 4 -> markMessageStatusMenu();
                case 5 -> displayLongestMessage();
                case 6 -> searchMessageByIDMenu();
                case 7 -> {
                    populateTestData();
                    JOptionPane.showMessageDialog(null, "Test data populated.");
                }
                default -> running = false;
            }
        }
    }

    // -------------------------
    // Sending messages
    // -------------------------
    public void sendMessage() {
        String recipient;

        if (contactList.isEmpty()) {
            recipient = getValidPhoneOrCancel();
            if (recipient == null) return;
        } else {
            String[] choices = {"Select Contact", "Enter New Number"};
            int pick = JOptionPane.showOptionDialog(null, "Choose recipient", "Send",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);

            if (pick == 0) { // select
                String[] contactsArr = contactList.toArray(new String[0]);
                recipient = (String) JOptionPane.showInputDialog(null, "Select contact:", "Contacts",
                        JOptionPane.QUESTION_MESSAGE, null, contactsArr, contactsArr[0]);
                if (recipient == null) return;
            } else {
                recipient = getValidPhoneOrCancel();
                if (recipient == null) return;
            }
        }

        if (blockedContacts.contains(recipient)) {
            JOptionPane.showMessageDialog(null, "Cannot send to blocked contact.");
            return;
        }

        String numStr = JOptionPane.showInputDialog(null, "How many messages do you want to send?");
        if (numStr == null) return;
        int count;
        try {
            count = Integer.parseInt(numStr);
            if (count <= 0) {
                JOptionPane.showMessageDialog(null, "Number must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number.");
            return;
        }

        for (int i = 0; i < count; i++) {
            String message = JOptionPane.showInputDialog(null, "Enter message (" + (i + 1) + " of " + count + "):");
            if (message == null) return;

            String[] actions = {"Send", "Store", "Discard"};
            int action = JOptionPane.showOptionDialog(null, "Choose action for this message", "Action",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, actions, actions[0]);

            String id = generateMessageId();
            switch (action) {
                case 0 -> sendMessageNow(message, id, recipient);
                case 1 -> storedMessages.add(message);
                case 2 -> disregardedMessages.add(message);
                default -> {
                    // do nothing
                }
            }
        }
    }

    private void sendMessageNow(String message, String id, String recipient) {
        sentMessages.add(message);
        uniqueMessageIds.add(id);
        recipientPhones.add(recipient);

        int seq = sentMessages.size(); 
        String hash = createMessageHash(id, seq);
        hashIds.add(hash);

        messageStatuses.add("sent");
        messageHistory.add("Sent to " + recipient + ": " + message);

        JOptionPane.showMessageDialog(null, "Message SENT\nID: " + id + "\nHash: " + hash + "\nContent: " + message.toUpperCase());
    }

    // -------------------------
    // Delete message by hash (menu)
    // -------------------------
    private void deleteMessageByHashMenu() {
        if (hashIds.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages to delete.");
            return;
        }
        String hash = JOptionPane.showInputDialog(null, "Enter the message HASH you want to delete:");
        if (hash == null || hash.isEmpty()) return;
        boolean ok = deleteMessageByHash(hash);
        if (ok) JOptionPane.showMessageDialog(null, "Message deleted.");
    }

    public boolean deleteMessageByHash(String hash) {
        int index = hashIds.indexOf(hash);
        if (index == -1) {
            JOptionPane.showMessageDialog(null, "Hash not found.");
            return false;
        }

        
        hashIds.remove(index);
        if (index < sentMessages.size()) sentMessages.remove(index);
        if (index < uniqueMessageIds.size()) uniqueMessageIds.remove(index);
        if (index < recipientPhones.size()) recipientPhones.remove(index);
        if (index < messageStatuses.size()) messageStatuses.remove(index);
        if (index < messageHistory.size()) messageHistory.remove(index);

        
        return true;
    }

    // -------------------------
    // Mark delivered/read menu
    // -------------------------
    private void markMessageStatusMenu() {
        if (uniqueMessageIds.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages available.");
            return;
        }
        // Providing user with list of hashes to choose from
        String[] hashes = hashIds.toArray(new String[0]);
        String selectedHash = (String) JOptionPane.showInputDialog(null, "Select message (by hash) to update status:",
                "Update Status", JOptionPane.QUESTION_MESSAGE, null, hashes, hashes[0]);
        if (selectedHash == null) return;

        String[] statuses = {"delivered", "read"};
        int pick = JOptionPane.showOptionDialog(null, "Choose new status", "Status",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, statuses, statuses[0]);
        if (pick < 0) return;

        int idx = hashIds.indexOf(selectedHash);
        if (idx == -1) {
            JOptionPane.showMessageDialog(null, "Message not found.");
            return;
        }
        messageStatuses.set(idx, statuses[pick]);
        JOptionPane.showMessageDialog(null, "Message status updated to: " + statuses[pick]);
    }
public void displayLongestMessage() {
    String longest = getLongestSentMessage();

    if (longest == null) {
        JOptionPane.showMessageDialog(null, 
            "No messages have been sent yet.", 
            "Longest Message", 
            JOptionPane.INFORMATION_MESSAGE);
    } else {
        JOptionPane.showMessageDialog(null, 
            "Longest Sent Message:\n\n" + longest,
            "Longest Message",
            JOptionPane.INFORMATION_MESSAGE);
    }
}

    // -------------------------
    // Message history & view
    // -------------------------
    public void viewMessageHistory() {
        if (sentMessages.isEmpty() && messageHistory.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No message history available.");
            return;
        }

        StringBuilder sb = new StringBuilder("*** MESSAGE HISTORY ***\n\n");
        // iterating by available messages 
        int size = Math.min(uniqueMessageIds.size(), hashIds.size());
        for (int i = 0; i < size; i++) {
            sb.append((i + 1)).append(".\n");
            sb.append("ID: ").append(uniqueMessageIds.get(i)).append("\n");
            sb.append("Hash: ").append(hashIds.get(i)).append("\n");
            if (i < recipientPhones.size()) sb.append("Recipient: ").append(recipientPhones.get(i)).append("\n");
            if (i < sentMessages.size()) sb.append("Message: ").append(sentMessages.get(i)).append("\n");
            if (i < messageStatuses.size()) sb.append("Status: ").append(messageStatuses.get(i)).append("\n");
            sb.append("\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // -------------------------
    // Search by ID (menu)
    // -------------------------
    private void searchMessageByIDMenu() {
        String id = JOptionPane.showInputDialog(null, "Enter message ID to search:");
        if (id == null || id.isEmpty()) return;
        String result = searchMessageByID(id);
        JOptionPane.showMessageDialog(null, result);
    }

    public String searchMessageByID(String id) {
        for (int i = 0; i < uniqueMessageIds.size(); i++) {
            if (uniqueMessageIds.get(i).equals(id)) {
                StringBuilder sb = new StringBuilder();
                sb.append("ID: ").append(uniqueMessageIds.get(i)).append("\n");
                if (i < hashIds.size()) sb.append("Hash: ").append(hashIds.get(i)).append("\n");
                if (i < recipientPhones.size()) sb.append("Recipient: ").append(recipientPhones.get(i)).append("\n");
                if (i < sentMessages.size()) sb.append("Message: ").append(sentMessages.get(i)).append("\n");
                if (i < messageStatuses.size()) sb.append("Status: ").append(messageStatuses.get(i)).append("\n");
                return sb.toString();
            }
        }
        return "Message ID not found.";
    }
    
    


    // -------------------------
    // Contacts management menu
    // -------------------------
 private void manageContactsMenu() {
        String[] options = {"Add Contact", "View Contacts", "Block Contact", "Unblock Contact", "Delete Contact", "Back"};
        int choice = JOptionPane.showOptionDialog(null, "Contacts Menu", "Contacts",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0 -> addContact();
            case 1 -> viewContacts();
            case 2 -> blockContact();
            case 3 -> unblockContact();
            case 4 -> deleteContact();
            default -> {
                // Back or closed
            }
        }
    }

    private void addContact() {
        String num = getValidPhoneOrCancel();
        if (num == null) return;

        if (contactList.contains(num)) {
            JOptionPane.showMessageDialog(null, "Contact already exists.");
            return;
        }
        if (blockedContacts.contains(num)) {
            JOptionPane.showMessageDialog(null, "This number is blocked. Unblock first.");
            return;
        }
        contactList.add(num);
        JOptionPane.showMessageDialog(null, "Contact added: " + num);
    }

    private void viewContacts() {
        if (contactList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No contacts.");
            return;
        }
        StringBuilder sb = new StringBuilder("*** CONTACTS ***\n\n");
        for (int i = 0; i < contactList.size(); i++) {
            sb.append((i + 1)).append(". ").append(contactList.get(i)).append("\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    private void blockContact() {
        if (contactList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No contacts to block.");
            return;
        }
        String[] arr = contactList.toArray(new String[0]);
        String selected = (String) JOptionPane.showInputDialog(null, "Select contact to block:", "Block Contact",
                JOptionPane.QUESTION_MESSAGE, null, arr, arr[0]);
        if (selected == null) return;
        contactList.remove(selected);
        if (!blockedContacts.contains(selected)) blockedContacts.add(selected);
        JOptionPane.showMessageDialog(null, "Contact blocked: " + selected);
    }

    private void unblockContact() {
        if (blockedContacts.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No blocked contacts.");
            return;
        }
        String[] arr = blockedContacts.toArray(new String[0]);
        String selected = (String) JOptionPane.showInputDialog(null, "Select contact to unblock:", "Unblock Contact",
                JOptionPane.QUESTION_MESSAGE, null, arr, arr[0]);
        if (selected == null) return;
        blockedContacts.remove(selected);
        if (!contactList.contains(selected)) contactList.add(selected);
        JOptionPane.showMessageDialog(null, "Contact unblocked: " + selected);
    }

    private void deleteContact() {
        if (contactList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No contacts to delete.");
            return;
        }
        String[] arr = contactList.toArray(new String[0]);
        String selected = (String) JOptionPane.showInputDialog(null, "Select contact to delete:", "Delete Contact",
                JOptionPane.QUESTION_MESSAGE, null, arr, arr[0]);
        if (selected == null) return;
        contactList.remove(selected);
        JOptionPane.showMessageDialog(null, "Contact deleted: " + selected);
    }

    // -------------------------
    // other cellphone validation
    // -------------------------
    private String getValidPhoneOrCancel() {
        String phone;
        do {
            phone = JOptionPane.showInputDialog(null, "Enter phone number (+27XXXXXXXXX):");
            if (phone == null) return null;
            if (!cellphoneValid(phone)) {
                JOptionPane.showMessageDialog(null, "Invalid phone format.");
            }
        } while (!cellphoneValid(phone));
        return phone;
    }

    // -------------------------
    // Test helpers
    // -------------------------
    public void populateTestData() {
        // clear
        sentMessages.clear();
        uniqueMessageIds.clear();
        hashIds.clear();
        recipientPhones.clear();
        messageStatuses.clear();
        messageHistory.clear();
        storedMessages.clear();
        disregardedMessages.clear();

        // sample sent messages
        sentMessages.add("Did you get the cake?");
        sentMessages.add("It is dinner time!");
        for (int i = 0; i < sentMessages.size(); i++) {
            String id = generateMessageId();
            uniqueMessageIds.add(id);
            hashIds.add(createMessageHash(id, i + 1));
            recipientPhones.add("+27838884567");
            messageStatuses.add("sent");
            messageHistory.add("Sent to +27838884567: " + sentMessages.get(i));
        }

        // sample stored / disregarded
        storedMessages.add("Where are you? You are late!");
        disregardedMessages.add("Yohoooo, I am at your gate.");
    }

    public int returnTotalMessages() {
        return sentMessages.size();
    }

    public String getLongestSentMessage() {
        if (sentMessages.isEmpty()) return null;
        String longest = sentMessages.get(0);
        for (String m : sentMessages) if (m.length() > longest.length()) longest = m;
        return longest;
    }

    public String createMessageHashPublic(String messageId, int seq) {
        return createMessageHash(messageId, seq);
    }
// add to Login class (test helper)
public void addTestMessage(String message, String id, String recipient) {
    // add message text and related metadata in the same way sendMessageNow does
    sentMessages.add(message);
    uniqueMessageIds.add(id);
    recipientPhones.add(recipient);

    int seq = sentMessages.size(); // sequence number
    String hash = createMessageHash(id, seq);
    hashIds.add(hash);

    messageStatuses.add("sent");
    messageHistory.add("Sent to " + recipient + ": " + message);
}

}

   
//this code is a continuation of part 2- the final product of the ChatApp 
