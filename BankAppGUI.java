import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

/**
 * BankAppGUI.java
 * The main application class using Java Swing for the user interface.
 * Handles both account creation and standard operations (deposit/withdraw/balance).
 */
public class BankAppGUI extends JFrame {

    // Aggregation: Map to hold all accounts (AccountNumber -> BankAccount)
    private final Map<String, BankAccount> accountManager = new HashMap<>();

    // GUI Components for Account Creation
    private JTextField accountField; // Used for NEW account number
    private JTextField nameField;    // Used for NEW account holder name
    private JTextField initialDepositField; // Used for NEW account initial deposit
    
    // GUI Components for Operations
    private JTextField amountField;  // Used for transaction amount
    private JTextField targetAccountField; // Used for TARGET account number

    // Display Components
    private JTextArea displayArea;
    private JLabel statusLabel;

    public BankAppGUI() {
        // 1. Frame Configuration
        setTitle("Bank Account Manager (OOP & Swing)");
        setSize(700, 500); // Increased size to accommodate new fields/panel
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15)); // Use BorderLayout for main frame

        // 2. Status and Display Area
        statusLabel = new JLabel("Welcome! Create a new account to begin."); 
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        displayArea = new JTextArea(10, 40);
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);

        // 3. Create Panels
        JPanel creationPanel = createCreationPanel(); // Panel for account creation (Right side)
        JPanel operationPanel = createOperationPanel(); // Panel for transactions (Left side)
        
        // 4. Add Panels to Frame
        add(statusLabel, BorderLayout.NORTH);
        add(operationPanel, BorderLayout.WEST);
        add(creationPanel, BorderLayout.EAST); 
        add(scrollPane, BorderLayout.CENTER);

        // 5. Final Setup
        setVisible(true);
        setLocationRelativeTo(null); // Center the frame
    }

    /**
     * Creates the panel for users to input details and create a new BankAccount.
     */
    private JPanel createCreationPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 1, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("👤 Create New Account"));

        // Account Holder Name
        panel.add(new JLabel("Holder Name:"));
        nameField = new JTextField(15);
        panel.add(nameField);
        
        // Account Number (must be unique)
        panel.add(new JLabel("New Account No:"));
        accountField = new JTextField(15);
        panel.add(accountField);

        // Initial Deposit
        panel.add(new JLabel("Initial Deposit ($):"));
        initialDepositField = new JTextField(15);
        panel.add(initialDepositField);

        JButton createButton = new JButton("CREATE ACCOUNT");
        createButton.setBackground(Color.GREEN.darker());
        createButton.setForeground(Color.WHITE);
        createButton.addActionListener(new CreationListener());
        panel.add(createButton);

        return panel;
    }
    
    /**
     * Creates the panel for standard banking operations (Deposit, Withdraw, Balance).
     */
    private JPanel createOperationPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("💳 Account Operations"));

        // Account Number (for operations)
        panel.add(new JLabel("Target Account No:"));
        targetAccountField = new JTextField(15);
        panel.add(targetAccountField); 
        
        // Amount (for deposit/withdraw)
        panel.add(new JLabel("Amount ($):"));
        amountField = new JTextField(15);
        panel.add(amountField);
        
        // Operation Buttons
        JButton depositButton = new JButton("Deposit");
        JButton withdrawButton = new JButton("Withdraw");
        JButton checkBalanceButton = new JButton("Check Balance");

        // Use lambda expressions to call the centralized transaction method
        depositButton.addActionListener(e -> performTransaction("DEPOSIT"));
        withdrawButton.addActionListener(e -> performTransaction("WITHDRAW"));
        checkBalanceButton.addActionListener(e -> performTransaction("BALANCE"));
        
        panel.add(depositButton);
        panel.add(withdrawButton);
        panel.add(checkBalanceButton);
        
        return panel;
    }

    /**
     * Centralized method to handle Deposit, Withdraw, and Balance operations.
     */
    private void performTransaction(String operation) {
        String accNum = targetAccountField.getText().trim();
        BankAccount account = accountManager.get(accNum);

        if (account == null) {
            statusLabel.setText("❌ Error: Target account number '" + accNum + "' not found.");
            return;
        }

        if ("BALANCE".equals(operation)) {
            statusLabel.setText("Balance Check Complete.");
            displayArea.append("\n--- BALANCE ---");
            displayArea.append("\nAccount: " + account.getAccountNumber() 
                             + " | Holder: " + account.getAccountHolder()
                             + " | Current Balance: " + account.getFormattedBalance());
            return;
        }

        // For DEPOSIT and WITHDRAW
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) {
                 statusLabel.setText("❌ Error: Transaction amount must be greater than zero.");
                 return;
            }
            
            boolean success = false;
            
            if ("DEPOSIT".equals(operation)) {
                success = account.deposit(amount);
                statusLabel.setText(success ? "✅ Deposit successful. Amount: $" + String.format("%.2f", amount) : "❌ Deposit failed.");
            } else if ("WITHDRAW".equals(operation)) {
                success = account.withdraw(amount);
                statusLabel.setText(success ? "✅ Withdrawal successful. Amount: $" + String.format("%.2f", amount) : "❌ Withdrawal failed: Insufficient funds.");
            }
            
            // Update display area after successful transaction
            if (success) {
                displayArea.append("\n--- " + operation + " ---");
                displayArea.append("\nAccount: " + account.getAccountNumber() 
                                 + " | New Balance: " + account.getFormattedBalance());
            }

        } catch (NumberFormatException ex) {
            statusLabel.setText("❌ Error: Please enter a valid numerical amount for transaction.");
        }
    }

    /**
     * Inner class to handle the "Create Account" button click.
     */
    private class CreationListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String newAccNum = accountField.getText().trim();
            String newHolderName = nameField.getText().trim();
            String initialDepositStr = initialDepositField.getText().trim();
            
            // Basic validation
            if (newAccNum.isEmpty() || newHolderName.isEmpty() || initialDepositStr.isEmpty()) {
                statusLabel.setText("❌ Error: All creation fields must be filled.");
                return;
            }

            // Check for unique account number
            if (accountManager.containsKey(newAccNum)) {
                statusLabel.setText("❌ Error: Account number " + newAccNum + " already exists.");
                return;
            }

            try {
                double initialDeposit = Double.parseDouble(initialDepositStr);
                if (initialDeposit < 0) {
                     statusLabel.setText("❌ Error: Initial deposit cannot be negative.");
                     return;
                }

                // OOP Principle: Create the new BankAccount object
                BankAccount newAccount = new BankAccount(newAccNum, newHolderName, initialDeposit);
                
                // Add it to the manager (Aggregation)
                accountManager.put(newAccNum, newAccount);

                // Update the GUI status
                statusLabel.setText("🎉 SUCCESS! Account " + newAccNum + " created for " + newHolderName + ".");
                displayArea.append("\n--- ACCOUNT CREATION ---");
                displayArea.append("\nAccount: " + newAccNum + " | Initial Balance: " + newAccount.getFormattedBalance());
                
                // Clear creation fields
                accountField.setText("");
                nameField.setText("");
                initialDepositField.setText("");

            } catch (NumberFormatException ex) {
                statusLabel.setText("❌ Error: Initial Deposit must be a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        // Standard Swing practice: ensures the GUI is created on the Event Dispatch Thread
        SwingUtilities.invokeLater(BankAppGUI::new);
    }
}