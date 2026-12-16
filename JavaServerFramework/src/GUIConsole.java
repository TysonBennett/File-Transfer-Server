/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author tyson
 */

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class GUIConsole extends JFrame implements ChatIF{
    // Timer for automatically refreshing active chatrooms
    private Timer roomRefreshTimer;

    // Declare GUI components
    
    // Buttons
    private JButton closeBtn = new JButton("Close");
    private JButton openBtn = new JButton("Open");
    private JButton sendBtn = new JButton("Send");
    private JButton quitBtn = new JButton("Quit");
    private JButton browseBtn = new JButton("Browse");
    private JButton uploadBtn = new JButton("Upload");
    private JButton fileTransferBtn = new JButton("File Transfer");
    private JButton backToChatBtn = new JButton("Back to Chat");
    private JButton yellBtn = new JButton("Yell");
    private JButton pmBtn = new JButton("Private Message");
    private JButton whoBtn = new JButton("Who's Here");
    private JButton changeNameBtn = new JButton("Change Name");
    private JButton joinRoomBtn = new JButton("Join Room");
    private JButton refreshRoomsBtn = new JButton("Refresh");
    private JButton joinSelectedRoomBtn = new JButton("Join Selected Room");
    private JButton refreshFilesBtn = new JButton("Refresh");
    private JButton downloadBtn = new JButton("Download Selected");
    
    // TextFields
    private JTextField portTxF = new JTextField("6000");
    private JTextField hostTxF = new JTextField("127.0.0.1");
    private JTextField messageTxF = new JTextField("");
    
    // Labels
    private JLabel portLb = new JLabel("Port: ", JLabel.RIGHT);
    private JLabel hostLb = new JLabel("Host: ", JLabel.RIGHT);
    private JLabel messageLb = new JLabel("Message: ", JLabel.RIGHT);
    private JLabel chosenFileLb = new JLabel("No File Selected");
    private JLabel usernameLb = new JLabel("Username: ");
    private JLabel currentRoomLb = new JLabel("Current Room: ");
    
    // Active chatroom list and model
    private DefaultListModel<String> roomListModel = new DefaultListModel<>();
    private JList<String> roomList = new JList<>(roomListModel);
    
    // List and model for available files on the server
    private DefaultListModel<String> fileListModel = new DefaultListModel<>();
    private JList<String> fileList = new JList<>(fileListModel);
    
    // Text area for displaying activities in the file transfer display
    private JTextArea ftpActivity = new JTextArea();
    
    // Store active chatroom names and user count
    private HashMap<String, Integer> activeRooms = new HashMap<>();
    
    // Layout manager for switching between views
    private CardLayout cardLayout = new CardLayout();
    
    // Main container for both application views
    private JPanel mainPanel = new JPanel(cardLayout);
    
    // Individual panels for each application view
    private JPanel chatPanel = new JPanel(new BorderLayout(10,10));
    private JPanel ftpPanel = new JPanel(new BorderLayout(10,10));
    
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
        setSize(900, 600);
        setMinimumSize(new Dimension(700,450));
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
        
        // Create a panel for displaying client information
        JPanel clientInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
            
            // Add client username and current room to the client info panel
            clientInfoPanel.add(usernameLb);
            clientInfoPanel.add(currentRoomLb);
            
        // Combine connection controls and client information
        JPanel chatTopPanel = new JPanel(new BorderLayout(5,5));
        
            // add connection and client info panels to the chat top panel
            chatTopPanel.add(connectionPanel, BorderLayout.NORTH);
            chatTopPanel.add(clientInfoPanel, BorderLayout.SOUTH);
            
        chatPanel.add(chatTopPanel, BorderLayout.NORTH);
        
        // Create a scrollable message display area
        JScrollPane messageScrollPane = new JScrollPane(messageList);
        
            // Add the message area to the middle of the window
            chatPanel.add(messageScrollPane, BorderLayout.CENTER);
            
            // Create active chatroom sidebar
            JPanel roomPanel = new JPanel(new BorderLayout(5,5));
            
                // Configure sidebar appearance and dimensions
                roomPanel.setBorder(BorderFactory.createTitledBorder("Active Chatrooms"));
                roomPanel.setPreferredSize(new Dimension(220,0));
                
                // Prevent the user from selecting multiple chatrooms
                roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                
                // Customize how each chatroom is displayed in the list
                roomList.setCellRenderer(new DefaultListCellRenderer(){
                    // Override the default component cell renderer
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list, Object value, int index,
                            boolean isSelected, boolean cellHasFocus){
                        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                        
                        // Get the room name and user count
                        String room = value.toString();
                        int userCount = activeRooms.getOrDefault(room, 0);
                        
                        // Display the room name and user count
                        setText(room + " (" + userCount + ")");
                        
                        // Return the component
                        return this;
                    }
                });
                
                // Create a scrollable list of active chatrooms
                JScrollPane roomScrollPane = new JScrollPane(roomList);
                
                // Add the room list and refresh button
                roomPanel.add(roomScrollPane, BorderLayout.CENTER);
                roomPanel.add(refreshRoomsBtn, BorderLayout.NORTH);
                
                // Create a panel for joining and creating chatrooms
                JPanel roomButtonPanel = new JPanel(new GridLayout(2,1,5,5));
                
                // Rename the existing join room button
                joinRoomBtn.setText("Create Room");
                
                // Add both buttons to the panel
                roomButtonPanel.add(joinSelectedRoomBtn);
                roomButtonPanel.add(joinRoomBtn);
                
                // Add the buttons to the bottom of the sidebar
                roomPanel.add(roomButtonPanel, BorderLayout.SOUTH);
                
            // Add the sidebar to the left side of the UI
            chatPanel.add(roomPanel, BorderLayout.WEST);
            
        // Create the message input panel
        JPanel messagePanel = new JPanel(new BorderLayout(5,5));
        
            // Add the message button and textfield
            messagePanel.add(messageLb, BorderLayout.WEST);
            messagePanel.add(messageTxF, BorderLayout.CENTER);
            
            // Create a panel for the send and quit buttons
            JPanel buttonPanel = new JPanel(new GridLayout(1,3,5,5));
            
                // Add both buttons to the button panel
                buttonPanel.add(sendBtn);
                buttonPanel.add(fileTransferBtn);
                buttonPanel.add(quitBtn);
            
            // Add the button panel to the message panel
            messagePanel.add(buttonPanel, BorderLayout.EAST);
        
        // Create the file transfer panel
        JPanel filePanel = new JPanel(new FlowLayout());
            
            // Add a titled border to the file transfer panel
            filePanel.setBorder(BorderFactory.createTitledBorder("File Transfer"));
            
            // Add the file browse button and selected file label
            filePanel.add(browseBtn);
            filePanel.add(chosenFileLb);
            filePanel.add(uploadBtn);
        
        // Create a panel for messaging command buttons
        JPanel commandPanel = new JPanel(new GridLayout(1,4,5,5));
        
            // Add chat command buttons to the command panel
            commandPanel.add(yellBtn);
            commandPanel.add(pmBtn);
            commandPanel.add(whoBtn);
            commandPanel.add(changeNameBtn);
            
        // Combine the message and input command panels
        JPanel chatBottomPanel = new JPanel(new BorderLayout(5,5));
        
            chatBottomPanel.add(messagePanel, BorderLayout.NORTH);
            chatBottomPanel.add(commandPanel, BorderLayout.SOUTH);
            
        // Add the combined panel to the chat view
        chatPanel.add(chatBottomPanel, BorderLayout.SOUTH);
        
        // Add navigation and file upload controls to the FTP view
        ftpPanel.add(backToChatBtn, BorderLayout.NORTH);
        
        // Create a panel for browsing available files on the server
        JPanel serverFilesPanel = new JPanel(new BorderLayout(5, 5));
        
            // Set the border for the above panel
            serverFilesPanel.setBorder(BorderFactory.createTitledBorder("Available Server Files"));
            
            // Only allow one file to be highlighted at once
            fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            
            // Create a scrollable list of files
            JScrollPane fileScrollPane = new JScrollPane(fileList);
            
        // Add the file list and its controls
        serverFilesPanel.add(refreshFilesBtn, BorderLayout.NORTH);
        serverFilesPanel.add(fileScrollPane, BorderLayout.CENTER);
        serverFilesPanel.add(downloadBtn, BorderLayout.SOUTH);
        
        // Add the server file browser to the FTP view
        ftpPanel.add(serverFilesPanel, BorderLayout.CENTER);
        
        // Configure file transfer area display
        ftpActivity.setEditable(false);
        ftpActivity.setLineWrap(true);
        ftpActivity.setWrapStyleWord(true);
        ftpActivity.setRows(5);
        
        // Create a scrollable activity log for ftp activity
        JScrollPane ftpActivityScrollPane = new JScrollPane(ftpActivity);
        ftpActivityScrollPane.setBorder(BorderFactory.createTitledBorder("File Transfer Activity"));
        
        // Combine upload controls and activity log
        JPanel ftpBottomPanel = new JPanel(new BorderLayout(5, 5));
        
            ftpBottomPanel.add(filePanel, BorderLayout.NORTH);
            ftpBottomPanel.add(ftpActivityScrollPane, BorderLayout.CENTER);
            
        // Add the panel to the FTP view
        ftpPanel.add(ftpBottomPanel, BorderLayout.SOUTH);
        
        // Register the chat and FTP panels with the cardlayout
        mainPanel.add(chatPanel, "CHAT");
        mainPanel.add(ftpPanel, "FTP");
        
        // Add the main panel to the application windoow
        add(mainPanel, BorderLayout.CENTER);
        
        // display the messaging view by default
        cardLayout.show(mainPanel, "CHAT");
        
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
        
        // Add button press event listeners for switching between the chat and FTP views
        fileTransferBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "FTP");

            if(client != null && client.isConnected()){
                client.requestFileList();
            }
        });
        
        backToChatBtn.addActionListener(e -> cardLayout.show(mainPanel, "CHAT"));
        
        // Refresh the list of available server files
        refreshFilesBtn.addActionListener(e -> {
            if(checkConnection()){
                client.requestFileList();
            }
        });

        // Download the selected server file
        downloadBtn.addActionListener(e -> {
            if(checkConnection()){
                String fileName = fileList.getSelectedValue();

                if(fileName != null){
                    client.requestFileDownload(fileName);
                }
                else{
                    display("Please select a file to download.");
                }
            }
        });
        
        // Add button press event listener for the yell button
        yellBtn.addActionListener(e -> {
            if(checkConnection()){
            String message = messageTxF.getText().trim();

                if(!message.isEmpty()){
                    client.sendYell(message);
                    messageTxF.setText("");
                }
            }
        });
        
        // Add button press event listener for the private message button
        pmBtn.addActionListener(e -> {
            if(checkConnection()){
                String message = messageTxF.getText().trim();

                if(!message.isEmpty()){
                    String recipient = JOptionPane.showInputDialog(this, "Enter the recipient's username:");

                    if(recipient != null && !recipient.trim().isEmpty()){
                        client.sendPrivateMessage(recipient.trim(), message);
                        messageTxF.setText("");
                    }
                }
            }
        });
        
        // Add button press event listener for the who's here button
        whoBtn.addActionListener(e -> {
            if(checkConnection()){
                client.requestLocalUsers();
            }
        });
        
        // Add button press event listener for the change name button
        changeNameBtn.addActionListener(e -> {
            if(checkConnection()){
                String username = JOptionPane.showInputDialog(this, "Enter your new username:");

                if(username != null){
                    username = username.trim();

                    if(!username.isEmpty() && !username.matches(".*\\s+.*")){
                        client.changeUsername(username);
                    }
                    else{
                        display("Please enter a username without spaces.");
                    }
                }
            }
        });
        
        // Add button press event listener for the join room button
        joinRoomBtn.addActionListener(e -> {
            if(checkConnection()){
                String room = JOptionPane.showInputDialog(this, "Enter a chatroom name:");

                if(room != null && !room.trim().isEmpty()){
                    client.joinRoom(room.trim());
                }
            }
        });
        
        // Refresh the list of active chatrooms
        refreshRoomsBtn.addActionListener(e -> {
            if(checkConnection()){
                client.requestActiveRooms();
            }
        });
        
        // Join the selected chatroom
        joinSelectedRoomBtn.addActionListener(e -> {
            // If the user is connected
            if(checkConnection()){
                // Get the selected room from the list
                String room = roomList.getSelectedValue();
                
                // If a room was selected
                if(room != null){
                    // join the room
                    client.joinRoom(room);
                    // update the room list
                    client.requestActiveRooms();
                }
                // If the room is null, print a warning
                else{
                    display("Please select a chatroom.");
                }
            }
        });
        
        // Allow messages to be sent by pressing enter
        messageTxF.addActionListener(e -> sendMessage());
        
        // Automatically refresh the room list every 3 seconds
        roomRefreshTimer = new Timer(3000, e -> {
            if(client != null && client.isConnected()){
                client.requestActiveRooms();
            }
            else{
                roomListModel.clear();
                activeRooms.clear();
                usernameLb.setText("username: --");
                currentRoomLb.setText("Current Room: --");
            }
        });
        
        // Start the automatic refresh timer
        roomRefreshTimer.start();
        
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
            
            // Get the list of active chatrooms
            client.requestActiveRooms();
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
                
                // Clear the active chatroom list
                roomListModel.clear();
                activeRooms.clear();
                usernameLb.setText("username: --");
                currentRoomLb.setText("Current Room: --");
                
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
    
    // Method for checking whether or not the client is connected to the server
    private boolean checkConnection(){
        // If the client is null or not connected, return false, else true
        if(client == null || !client.isConnected()){
            display("Not connected to the server.");
            return false;
        }
        
        return true;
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
    
    // Method for updating the list of active chatrooms
    public void updateActiveRooms(HashMap<String, Integer> rooms){
        // Use swing utilities to implement a delayed task
        SwingUtilities.invokeLater(() -> {
            // if the new rooms match what is displayed, just return
            if(activeRooms.equals(rooms)){
                return;
            }
            
            // Remember what room the user currently has selected
            String selectedRoom = roomList.getSelectedValue();
            
            // Store the updated room information
            activeRooms = new HashMap<>(rooms);
            
            // Clear the existing room list
            roomListModel.clear();
            
            // Add each room to the list in alphabetical order
            activeRooms.keySet().stream()
                    .sorted()
                    .forEach(room -> roomListModel.addElement(room));
            
            // Rehighlight the previously selected room
            if(selectedRoom != null){
                roomList.setSelectedValue(selectedRoom, true);
            }
        });
    }
    
    // Method for updating client info when invoked
    public void updateClientInfo(String username, String room){
        // Create a thread to update username and room
        SwingUtilities.invokeLater(() -> {
            usernameLb.setText("Username: " + username);
            currentRoomLb.setText("Current Room: " + room);
        });
    }
    
    // Method for updating the list of available files in the FTP view
    public void updateFileList(ArrayList<String> files){
        // Add a thread to update the list
        SwingUtilities.invokeLater(() -> {
            // Remember the currently selected file
            String selectedFile = fileList.getSelectedValue();
            
            // Clear the previous file list
            fileListModel.clear();

            // Add files in alphabetical order
            files.stream()
                .sorted()
                .forEach(file -> fileListModel.addElement(file));

            // Restore the previously selected file
            if(selectedFile != null){
                fileList.setSelectedValue(selectedFile, true);
            }
        });
    }
    
    // Declare a main method
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new GUIConsole());
    }
}
