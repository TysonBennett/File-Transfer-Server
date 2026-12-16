/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author tyson
 */

import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class GUIConsole extends JFrame implements ChatIF{
    // Declare GUI components
    
    // Buttons
    private JButton closeBtn = new JButton("Close");
    private JButton openBtn = new JButton("Open");
    private JButton sendBtn = new JButton("Send");
    private JButton quitBtn = new JButton("Quit");
    private JButton browseBtn = new JButton("Browse");
    private JButton uploadBtn = new JButton("Upload");
    
    // TextFields
    private JTextField portTxF = new JTextField("5555");
    private JTextField hostTxF = new JTextField("127.0.0.1");
    private JTextField messageTxF = new JTextField("");
    
    // Labels
    private JLabel portLb = new JLabel("Port: ", JLabel.RIGHT);
    private JLabel hostLb = new JLabel("Host: ", JLabel.RIGHT);
    private JLabel messageLb = new JLabel("Message: ", JLabel.RIGHT);
    private JLabel chosenFileLb = new JLabel("No File Selected");
    
    // Message Display
    private JTextArea messageList = new JTextArea();
    
    // Reference our chat client
    private ChatClient client;
    
    // Reference our selected file
    private File chosenFile;
    
    // Override the display method from ChatIF
    @Override
    public void display(String message){
        
        // Queue new message to display when possible
        SwingUtilities.invokeLater(() ->
        {
            messageList.append(message + "\n");
            messageList.setCaretPosition(messageList.getDocument().getLength());
        });

    }
    
    // Add a constructor for putting together our GUI console
    public GUIConsole(){
        // Set up the application window
        setTitle("Chat Client Application");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set up message display area
        messageList.setEditable(false);
        messageList.setLineWrap(true);
        messageList.setWrapStyleWord(true);
        
        // Set up the window layout
        setLayout(new BorderLayout());
        
        // Create a connection panel
        JPanel connectionPanel = new JPanel(new GridLayout(2,3,5,5));
        
            // Add connection controls
            connectionPanel.add(hostLb);
            connectionPanel.add(hostTxF);
            connectionPanel.add(openBtn);
            connectionPanel.add(portLb);
            connectionPanel.add(portTxF);
            connectionPanel.add(closeBtn);
        
            // Move this connection panel to the top of the window
            add(connectionPanel, BorderLayout.NORTH);
        
        
        // Create a scrollable message display area
        JScrollPane messageScrollPane = new JScrollPane(messageList);
        
            // Add the message area to the middle of the window
            add(messageScrollPane, BorderLayout.CENTER);
            
        // Create the message input panel
        JPanel messagePanel = new JPanel(new BorderLayout(5,5));
        
            // Add the message button and textfield
            messagePanel.add(messageLb, BorderLayout.WEST);
            messagePanel.add(messageTxF, BorderLayout.CENTER);
            
            // Create a panel for the send and quit buttons
            JPanel buttonPanel = new JPanel(new GridLayout(1,2,5,5));
            
                // Add both buttons to the button panel
                buttonPanel.add(sendBtn);
                buttonPanel.add(quitBtn);
            
            // Add the button panel to the message panel
            messagePanel.add(buttonPanel, BorderLayout.EAST);
        
        // Create the file transfer panel
        JPanel filePanel = new JPanel(new FlowLayout());
            
            // Add a titled border to the file transfer panel
            filePanel.setBorder(
                BorderFactory.createTitledBorder("File Transfer"));
            
            // Add the file browse button and selected file label
            filePanel.add(browseBtn);
            filePanel.add(chosenFileLb);
            filePanel.add(uploadBtn);
        
        // Add a new panel to the bottom of the UI to contain both the message panel and file panel
        JPanel bottomPanel = new JPanel(new GridLayout(2,1));
            
            // Add the messagePanel and filePanel to the new bottomPanel
            bottomPanel.add(messagePanel);
            bottomPanel.add(filePanel);
            
        // Add the bottom panel to the south of the GUI
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Add button press event listeners that open or close server connection
        openBtn.addActionListener(e -> openServerConnection());
        closeBtn.addActionListener(e -> closeServerConnection());
        
        // Add button press event listeners that sends messages and quit the application
        sendBtn.addActionListener(e -> sendMessage());
        quitBtn.addActionListener(e -> quit());
        
        // Add a button press event listener that opens the JFileChooser
        browseBtn.addActionListener(e -> browseFiles());
        
        // Add button press event listeners for upload and download buttons
        uploadBtn.addActionListener(e -> uploadFiles());
        
        // Allow messages to be sent by pressing enter
        messageTxF.addActionListener(e -> sendMessage());
        
        // Make the window visible
        setVisible(true);
    }
    
    // Add a method for establishing connection to the server
    private void openServerConnection(){
        
        // Check if the client is already connected to the server
        if(client != null && client.isConnected()){
            display("Already connected to the server.");
            return;
        }
        
        // Try connecting to the server
        try{
            // Get host and port from their respective text fields
            String host = hostTxF.getText().trim();
            int port = Integer.parseInt(portTxF.getText().trim());
            
            // Create client connection using input host and port, and this chat client UI
            client = new ChatClient(host, port, this);
        }
        // catch number format and IO exceptions
        catch(NumberFormatException nfe){
            display("Invalid port number.");
        }
        catch(IOException ioe){
            display("Failed to connect to the server.");
        }
    }
    
    // Add a method for closing client connection to the server
    private void closeServerConnection(){
        
        // if the client exists and is connected
        if(client != null && client.isConnected()){
            // Try closing connection to the server
            try{
                client.closeConnection();
                display("Disconnected from the server.");
            }
            catch(IOException ioe){
                display("Failed to disconnect from the server.");
            }
        }
        // If its not connected to the server
        else{
            // Print out a message letting the user know they are not connected
            display("Not connected to the server.");
        }
    }
    
    // Method for sending messages from the ui to the chat client
    private void sendMessage(){
        
        // Make sure the client is connected to the server first
        if(client == null || !client.isConnected()){
            display("Not connected to the server.");
            return;
        }
        
        // Get the message the user wants to send to the server
        String message = messageTxF.getText().trim();
        
        // If the message is empty, return
        if(message.isEmpty()){
            return;
        }
        
        // If the messa is not a command, display it locally
        if(!message.startsWith("#")){
            display("You: " + message);
        }
        
        // Send the message to the chat client
        client.handleMessageFromClientUI(message);
        
        // Clear the message input field and set focus to message input field
        messageTxF.setText("");
        messageTxF.requestFocusInWindow();
    }
    
    // Method for opening JFileChooser so the user can see files from their own computer
    private void browseFiles(){
        // Create a JFileChooser
        JFileChooser fileChooser = new JFileChooser();
        
        // Open the file selection dialog box
        int result = fileChooser.showOpenDialog(this);
        
        // Check to see if the user has selected a file
        if(result == JFileChooser.APPROVE_OPTION){
            // Set the chosen file variable as the selected file
            chosenFile = fileChooser.getSelectedFile();
            
            // Display the chosen file's name in the chosen file label
            chosenFileLb.setText(chosenFile.getName());
        }
    }
    
    // Method for uploading files from the client to the server
    private void uploadFiles(){
        // Make sure the client is connected to the server first
        if(client == null || !client.isConnected()){
            display("You are not connected to the server.");
            return;
        }
        
        // Make sure a file to upload has already been chosen
        if(chosenFile == null){
            display("No file selected for upload.");
            return;
        }
        
        // Upload the chosen file from the client to the server
        client.uploadFile(chosenFile);
    }
    
    // Add a method for quitting the chat client
    private void quit(){
        // If the client is not null, quit
        if(client != null){
            client.quit();
        }
        // if the client is null, just close the application
        else{
            System.exit(0);
        }
    }
    
    // Declare a main method
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new GUIConsole());
    }
}
